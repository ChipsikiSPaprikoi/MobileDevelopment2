package com.example.pocketpcworkshop.data.catalog;

import com.example.pocketpcworkshop.domain.model.ComponentCategory;
import com.example.pocketpcworkshop.domain.repository.CatalogLoadCallback;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class RemoteCatalogRepositoryTest {
    static String packaged() throws IOException {
        try (InputStream input = RemoteCatalogRepositoryTest.class.getResourceAsStream("/catalog/components.json")) {
            assertNotNull(input);
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
    private static String priced(String json, long price) throws Exception {
        JSONObject root = new JSONObject(json);
        root.getJSONArray("components").getJSONObject(0).put("marketPrice", price);
        return root.toString();
    }
    private static final class MemoryCache implements CatalogCache {
        String text; int writes; boolean failWrite;
        MemoryCache(String text) { this.text = text; }
        @Override public String read() throws IOException {
            if (text == null) throw new IOException("No cache");
            return text;
        }
        @Override public void write(String json) throws IOException {
            if (failWrite) throw new IOException("Disk full");
            writes++; text = json;
        }
    }
    private static final class Completion implements CatalogLoadCallback {
        int loaded, failed;
        @Override public void onLoaded() { loaded++; }
        @Override public void onFailure() { failed++; }
    }
    private static CatalogJsonSource offline() { return () -> { throw new IOException("Offline"); }; }

    @Test public void serverDataIsUsedAndCachedBeforeNotifyingAllWaiters() throws Exception {
        String seed = packaged(), server = priced(seed, 5123);
        MemoryCache cache = new MemoryCache(seed);
        List<Runnable> jobs = new ArrayList<>();
        int[] requests = {0};
        RemoteCatalogRepository repository = new RemoteCatalogRepository(() -> { requests[0]++; return server; }, cache, () -> seed, jobs::add);
        Completion first = new Completion(), second = new Completion();
        repository.load(first); repository.load(second);
        assertFalse(repository.isLoaded()); assertEquals(1, jobs.size()); assertEquals(0, first.loaded);
        jobs.remove(0).run();
        assertEquals(1, requests[0]); assertEquals(1, first.loaded); assertEquals(1, second.loaded);
        assertEquals(RemoteCatalogRepository.Source.REMOTE, repository.getSource());
        assertEquals(Long.valueOf(5123), repository.findComponent("amd-ryzen-3-4100").getMarketPrice());
        assertEquals(server, cache.text); assertEquals(1, cache.writes);
        assertEquals(20, repository.getComponents(ComponentCategory.CPU).size());
        repository.load(first);
        assertEquals(2, first.loaded); assertEquals(1, requests[0]);
    }
    @Test public void nextProcessUsesLastGoodCacheWhenOffline() throws Exception {
        String seed = packaged();
        MemoryCache cache = new MemoryCache(null);
        RemoteCatalogRepository online = new RemoteCatalogRepository(() -> pricedUnchecked(seed), cache, () -> seed, Runnable::run);
        online.load(new Completion());
        RemoteCatalogRepository reopened = new RemoteCatalogRepository(offline(), cache, () -> seed, Runnable::run);
        Completion callback = new Completion(); reopened.load(callback);
        assertEquals(1, callback.loaded); assertEquals(0, callback.failed);
        assertEquals(RemoteCatalogRepository.Source.CACHE, reopened.getSource());
        assertEquals(Long.valueOf(5123), reopened.findComponent("amd-ryzen-3-4100").getMarketPrice());
    }
    private static String pricedUnchecked(String seed) throws IOException {
        try { return priced(seed, 5123); } catch (Exception error) { throw new IOException(error); }
    }
    @Test public void firstOfflineLaunchOrCorruptCacheFallsBackToBundledCatalog() throws Exception {
        String seed = packaged();
        for (String invalid : new String[]{null, "<html>404</html>", "{}"}) {
            RemoteCatalogRepository repository = new RemoteCatalogRepository(offline(), new MemoryCache(invalid), () -> seed, Runnable::run);
            Completion result = new Completion(); repository.load(result);
            assertEquals(1, result.loaded);
            assertEquals(RemoteCatalogRepository.Source.BUNDLED, repository.getSource());
            assertEquals(Long.valueOf(4500), repository.findComponent("amd-ryzen-3-4100").getMarketPrice());
        }
    }
    @Test public void invalidServerPayloadCannotReplaceTheLastGoodCache() throws Exception {
        String seed = packaged(), cached = priced(seed, 5123);
        JSONObject missing = new JSONObject(seed); missing.getJSONArray("components").remove(1); // Not an order reference: all saved IDs must be preserved.
        JSONObject changedCategory = new JSONObject(seed);
        changedCategory.getJSONArray("components").getJSONObject(0).put("category", "GPU");
        for (String invalid : new String[]{"not json", "{}", missing.toString(), changedCategory.toString()}) {
            MemoryCache cache = new MemoryCache(cached);
            RemoteCatalogRepository repository = new RemoteCatalogRepository(() -> invalid, cache, () -> seed, Runnable::run);
            repository.load(new Completion());
            assertEquals(RemoteCatalogRepository.Source.CACHE, repository.getSource());
            assertEquals(0, cache.writes); assertEquals(cached, cache.text);
        }
    }
    @Test public void failedCacheWriteDoesNotDiscardSuccessfulServerLoad() throws Exception {
        String seed = packaged(); MemoryCache cache = new MemoryCache(seed); cache.failWrite = true;
        RemoteCatalogRepository repository = new RemoteCatalogRepository(() -> pricedUnchecked(seed), cache, () -> seed, Runnable::run);
        Completion result = new Completion(); repository.load(result);
        assertEquals(1, result.loaded); assertEquals(RemoteCatalogRepository.Source.REMOTE, repository.getSource());
        assertEquals(Long.valueOf(5123), repository.findComponent("amd-ryzen-3-4100").getMarketPrice());
        assertEquals(seed, cache.text);
    }
    @Test public void totalFailureNotifiesAllWaitersAndAllowsRetry() throws Exception {
        String seed = packaged(); String[] response = {"{}"}; List<Runnable> jobs = new ArrayList<>();
        RemoteCatalogRepository repository = new RemoteCatalogRepository(() -> response[0], new MemoryCache(null), offline(), jobs::add);
        Completion first = new Completion(), second = new Completion();
        repository.load(first); repository.load(second); jobs.remove(0).run();
        assertEquals(1, first.failed); assertEquals(1, second.failed); assertFalse(repository.isLoaded());
        response[0] = seed; repository.load(first); jobs.remove(0).run();
        assertEquals(1, first.loaded); assertTrue(repository.isLoaded());
    }
}
