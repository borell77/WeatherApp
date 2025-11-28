package com.example.weatherapp;

import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class WeatherDetailActivity extends AppCompatActivity {

    private TextView textCityName, textCurrentTemp, textCurrentIcon;
    private RecyclerView recyclerView;
    private ForecastAdapter adapter;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather_detail);

        // Инициализация UI
        textCityName = findViewById(R.id.textCityName);
        textCurrentTemp = findViewById(R.id.textCurrentTemp);
        textCurrentIcon = findViewById(R.id.textCurrentIcon);
        recyclerView = findViewById(R.id.recyclerViewForecast);
        progressBar = findViewById(R.id.progressBar);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ForecastAdapter(java.util.Collections.emptyList());
        recyclerView.setAdapter(adapter);

        // Получаем город из Intent
        String cityName = getIntent().getStringExtra("city_name");
        if (cityName == null) {
            Toast.makeText(this, "Ошибка: город не указан", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        textCityName.setText(cityName);

        // Загружаем погоду
        loadWeather(cityName);
    }

    private void loadWeather(String cityName) {
        progressBar.setVisibility(android.view.View.VISIBLE);

        new WeatherService().getWeather(cityName).enqueue(new retrofit2.Callback<WeatherResponse>() {
            @Override
            public void onResponse(retrofit2.Call<WeatherResponse> call, retrofit2.Response<WeatherResponse> response) {
                progressBar.setVisibility(android.view.View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    WeatherResponse data = response.body();
                    if (data.days.isEmpty()) return;

                    // Текущая погода — первый день
                    WeatherResponse.Day today = data.days.get(0);
                    textCurrentTemp.setText((int) today.temp + "°C");
                    textCurrentIcon.setText(getWeatherEmoji(today.icon));

                    // Прогноз: сегодня + следующие 6 дней (всего 7)
                    java.util.List<WeatherResponse.Day> forecast = data.days.subList(0, Math.min(7, data.days.size()));
                    adapter.updateForecast(forecast);

                } else {
                    Toast.makeText(WeatherDetailActivity.this, "Город не найден", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(retrofit2.Call<WeatherResponse> call, Throwable t) {
                progressBar.setVisibility(android.view.View.GONE);
                Toast.makeText(WeatherDetailActivity.this, "Ошибка сети", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String getWeatherEmoji(String icon) {
        if (icon == null) return "❓";
        switch (icon) {
            case "clear-day": return "☀️";
            case "clear-night": return "🌙";
            case "partly-cloudy-day": return "⛅";
            case "partly-cloudy-night": return "☁️";
            case "cloudy": return "☁️";
            case "rain": return "🌧️";
            case "snow": return "❄️";
            case "sleet": return "🌨️";
            case "wind": return "💨";
            case "fog": return "🌫️";
            default: return "🌤️";
        }
    }
}