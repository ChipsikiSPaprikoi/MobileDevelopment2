package com.example.pocketpcworkshop.data.catalog;

import java.io.IOException;
import java.io.StringReader;
import java.util.concurrent.TimeUnit;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.Test;
import retrofit2.Retrofit;
import static org.junit.Assert.*;

public class RetrofitCatalogDataSourceTest {
    private RetrofitCatalogDataSource source(MockWebServer server) {
        return new RetrofitCatalogDataSource(new Retrofit.Builder().baseUrl(server.url("/pocket-pc-catalog/"))
                .build().create(CatalogApi.class));
    }
    @Test public void requestsTheJsonEndpointAndDecodesAllComponents() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            String expected = RemoteCatalogRepositoryTest.packaged();
            server.enqueue(new MockResponse().setHeader("Content-Type", "application/json; charset=utf-8").setBody(expected));
            String actual = source(server).read();
            assertEquals(expected, actual);
            assertEquals(180, new CatalogJsonReader().read(new StringReader(actual)).size());
            okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(1, TimeUnit.SECONDS);
            assertNotNull(request); assertEquals("GET", request.getMethod());
            assertEquals("/pocket-pc-catalog/components.json", request.getPath());
        }
    }
    @Test public void rejectsHttpErrorsInsteadOfTreatingTheirBodiesAsCatalogs() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.enqueue(new MockResponse().setResponseCode(404).setBody("<html>Not found</html>"));
            IOException error = assertThrows(IOException.class, () -> source(server).read());
            assertTrue(error.getMessage().contains("404"));
        }
    }
    @Test public void rejectsOversizedResponses() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.enqueue(new MockResponse().setBody("x".repeat(2 * 1024 * 1024 + 1)));
            assertThrows(IOException.class, () -> source(server).read());
        }
    }
}
