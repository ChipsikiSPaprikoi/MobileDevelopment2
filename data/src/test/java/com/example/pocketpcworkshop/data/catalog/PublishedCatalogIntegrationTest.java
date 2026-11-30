package com.example.pocketpcworkshop.data.catalog;

import com.example.pocketpcworkshop.domain.repository.CatalogLoadCallback;
import org.junit.Assume;
import org.junit.Test;
import static org.junit.Assert.*;

/** Opt-in live check; normal test runs never depend on an external server. */
public class PublishedCatalogIntegrationTest {
    @Test public void githubPagesCatalogLoadsThroughTheProductionRetrofitClient() throws Exception {
        Assume.assumeTrue("Set POCKET_CATALOG_LIVE_TEST=1 to check GitHub Pages",
                "1".equals(System.getenv("POCKET_CATALOG_LIVE_TEST")));
        String bundled = RemoteCatalogRepositoryTest.packaged();
        String[] cached = {bundled};
        CatalogCache cache = new CatalogCache() {
            @Override public String read() { return cached[0]; }
            @Override public void write(String json) { cached[0] = json; }
        };
        RemoteCatalogRepository repository = new RemoteCatalogRepository(
                RetrofitCatalogDataSource.create(),cache,() -> bundled,Runnable::run);
        boolean[] loaded = {false};
        repository.load(new CatalogLoadCallback() {
            @Override public void onLoaded() { loaded[0] = true; }
            @Override public void onFailure() { fail("Published catalog unavailable"); }
        });
        assertTrue(loaded[0]);
        assertEquals("Fallback must not mask a failed live request", RemoteCatalogRepository.Source.REMOTE, repository.getSource());
        int count = 0;
        for (com.example.pocketpcworkshop.domain.model.ComponentCategory category : repository.getCategories())
            count += repository.getComponents(category).size();
        assertEquals(180,count);
        assertNotNull(repository.findComponent("amd-ryzen-3-4100"));
        assertNotNull(repository.findComponent("noctua-nf-a14x25-g2-pwm"));
    }
}
