package com.example.previsaotempo;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface ApiService {

    @GET("weather")
    Call<WeatherResponse> getWeather(
            @Query("woeid") String woeid,
            @Query("key") String apiKey
    );

}