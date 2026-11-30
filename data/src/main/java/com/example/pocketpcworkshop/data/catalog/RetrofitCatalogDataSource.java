package com.example.pocketpcworkshop.data.catalog;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;
import okhttp3.ResponseBody;
import retrofit2.Response;
import retrofit2.Retrofit;

/** Called only by the catalog worker, including decoding and validation. */
public final class RetrofitCatalogDataSource implements CatalogJsonSource {
    public static final String BASE_URL = "https://chipsikispaprikoi.github.io/pocket-pc-catalog/";
    private final CatalogApi api;
    public static RetrofitCatalogDataSource create() {
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(5, TimeUnit.SECONDS).readTimeout(5, TimeUnit.SECONDS)
                .callTimeout(10, TimeUnit.SECONDS).build();
        return new RetrofitCatalogDataSource(new Retrofit.Builder().baseUrl(BASE_URL)
                .client(client).build().create(CatalogApi.class));
    }
    public RetrofitCatalogDataSource(CatalogApi api) { this.api = api; }
    @Override public String read() throws IOException {
        Response<ResponseBody> response = api.getCatalog().execute();
        if (!response.isSuccessful()) {
            if (response.errorBody() != null) response.errorBody().close();
            throw new IOException("Catalog HTTP " + response.code());
        }
        ResponseBody body = response.body();
        if (body == null) throw new IOException("Empty catalog response");
        try (ResponseBody closeable = body;
             Reader reader = new InputStreamReader(closeable.byteStream(), StandardCharsets.UTF_8)) {
            return CatalogJsonText.read(reader);
        }
    }
}
