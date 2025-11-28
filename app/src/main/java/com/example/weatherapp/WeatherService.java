package com.example.weatherapp;

import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class WeatherService {
    private static final String BASE_URL = "https://weather.visualcrossing.com/";
    private static final String API_KEY = "93H3Z8XVLQR3S6NCT62WDHGDQ";

    private WeatherApi api;

    public WeatherService() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        api = retrofit.create(WeatherApi.class);
    }

    public retrofit2.Call<WeatherResponse> getWeather(String city) {
        return api.getCurrentWeather(city, API_KEY, "metric", null);
    }
    public void checkIfCityExists(String city, Callback<Boolean> callback) {
        getWeather(city).enqueue(new retrofit2.Callback<WeatherResponse>() {
            @Override
            public void onResponse(retrofit2.Call<WeatherResponse> call, retrofit2.Response<WeatherResponse> response) {
                boolean exists = response.isSuccessful() && response.body() != null && !response.body().days.isEmpty();
                callback.onResult(exists);
            }

            @Override
            public void onFailure(retrofit2.Call<WeatherResponse> call, Throwable t) {
                callback.onResult(false);
            }
        });
    }

    public interface Callback<T> {
        void onResult(T result);
    }
}