package com.example.weatherapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class MainActivity extends AppCompatActivity {

    private MainViewModel viewModel;
    private CityAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TextView weatherTextView = findViewById(R.id.textWeatherInfo);
        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        Button addButton = findViewById(R.id.buttonAddCity);

        adapter = new CityAdapter(new CityAdapter.OnCityActionListener() {
            @Override
            public void onShowWeather(City city) {
                // БЫЛО: viewModel.loadWeatherForCity(city.name);
                // СТАЛО: открываем новый экран
                Intent intent = new Intent(MainActivity.this, WeatherDetailActivity.class);
                intent.putExtra("city_name", city.name);
                startActivity(intent);
            }

            @Override
            public void onDelete(City city) {
                viewModel.deleteCity(city);
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);
        viewModel.cities.observe(this, adapter::submitList);
        viewModel.getWeatherInfo().observe(this, weatherTextView::setText);

        addButton.setOnClickListener(v -> {
            startActivity(new Intent(this, AddCityActivity.class));
        });
    }
}