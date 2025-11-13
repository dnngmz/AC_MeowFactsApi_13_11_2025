package com.example.ac_meowfactsapi_13_11_2025.api;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface MeowApi {
    // Example: https://meowfacts.herokuapp.com/?lang=esp&id=0
    @GET(".")
    Call<MeowResponse> getFactById(@Query("lang") String lang, @Query("id") int id);

    // Random fact in Spanish
    @GET(".")
    Call<MeowResponse> getRandomFact(@Query("lang") String lang);
}
