package com.example.weatherapp;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface WeatherApi {
    @GET("VisualCrossingWebServices/rest/services/timeline/{location}")
    Call<WeatherResponse> getCurrentWeather(
            @Path("location") String location,
            @Query("key") String apiKey,
            @Query("unitGroup") String unitGroup,
            @Query("include") String include  // может быть null
    );
}