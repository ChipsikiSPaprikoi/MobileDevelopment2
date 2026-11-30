package com.example.pocketpcworkshop.data.catalog;

import com.example.pocketpcworkshop.data.orders.CatalogOrderTemplates;
import com.example.pocketpcworkshop.domain.model.Component;
import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import com.example.pocketpcworkshop.domain.repository.CatalogLoadCallback;
import com.example.pocketpcworkshop.domain.repository.CatalogRepository;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;

/** One validated snapshot per process: network, last good cache, then bundled fallback. */
public final class RemoteCatalogRepository implements CatalogRepository {
    public enum Source { REMOTE, CACHE, BUNDLED }
    private final CatalogJsonSource remote, bundled;
    private final CatalogCache cache;
    private final Executor worker;
    private final List<CatalogLoadCallback> waiting = new ArrayList<>();
    private volatile LocalCatalogRepository snapshot;
    private volatile Source source;
    private boolean loading;

    public RemoteCatalogRepository(CatalogJsonSource remote, CatalogCache cache,
                                   CatalogJsonSource bundled, Executor worker) {
        this.remote = remote; this.cache = cache; this.bundled = bundled; this.worker = worker;
    }
    @Override public boolean isLoaded() { return snapshot != null; }
    public Source getSource() { return source; }
    @Override public void load(CatalogLoadCallback callback) {
        synchronized (this) {
            if (!isLoaded()) {
                waiting.add(callback);
                if (!loading) { loading = true; worker.execute(this::prepare); }
                return;
            }
        }
        callback.onLoaded();
    }
    private void prepare() {
        LocalCatalogRepository fallback = null, result = null;
        Source selected = null;
        try { fallback = parse(bundled.read(), null); } catch (IOException ignored) { }
        try {
            String json = remote.read();
            result = parse(json, fallback);
            selected = Source.REMOTE;
            // A cache write failure must not discard a valid server response.
            try { cache.write(json); } catch (IOException ignored) { }
        } catch (IOException ignored) { }
        if (result == null) {
            try { result = parse(cache.read(), fallback); selected = Source.CACHE; }
            catch (IOException ignored) { }
        }
        if (result == null && fallback != null) { result = fallback; selected = Source.BUNDLED; }
        List<CatalogLoadCallback> callbacks;
        synchronized (this) {
            source = selected;
            snapshot = result;
            loading = false;
            callbacks = new ArrayList<>(waiting);
            waiting.clear();
        }
        for (CatalogLoadCallback callback : callbacks) {
            if (result != null) callback.onLoaded(); else callback.onFailure();
        }
    }
    private LocalCatalogRepository parse(String json, LocalCatalogRepository baseline) throws IOException {
        try {
            LocalCatalogRepository candidate = new LocalCatalogRepository(new CatalogJsonReader().read(new StringReader(json)));
            if (baseline != null) {
                for (ComponentCategory category : baseline.getCategories()) {
                    for (Component existing : baseline.getComponents(category)) {
                        Component updated = candidate.findComponent(existing.getId());
                        if (updated == null || updated.getCategory() != category)
                            throw new IOException("Catalog removed or changed a saved component: " + existing.getId());
                    }
                }
            }
            // Existing orders require these configurations even when only the guest catalog is open.
            CatalogOrderTemplates.create(candidate);
            return candidate;
        } catch (IllegalArgumentException error) { throw new IOException("Incompatible catalog", error); }
    }
    private LocalCatalogRepository ready() {
        LocalCatalogRepository current = snapshot;
        if (current == null) throw new IllegalStateException("Load the catalog before reading it");
        return current;
    }
    @Override public List<ComponentCategory> getCategories() { return ready().getCategories(); }
    @Override public List<Component> getComponents(ComponentCategory category) { return ready().getComponents(category); }
    @Override public Component findComponent(String id) { return ready().findComponent(id); }
}
