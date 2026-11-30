package com.example.pocketpcworkshop.data.catalog;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Streaming;

public interface CatalogApi {
    @Streaming @GET("components.json") Call<ResponseBody> getCatalog();
}
