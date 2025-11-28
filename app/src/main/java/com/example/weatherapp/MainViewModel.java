package com.example.weatherapp;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.room.Room;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainViewModel extends AndroidViewModel {
    private CityDao cityDao;
    private WeatherService weatherService;
    public LiveData<List<City>> cities;
    private MutableLiveData<String> weatherInfo = new MutableLiveData<>();

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public MainViewModel(Application application) {
        super(application);
        // Инициализация базы данных
        CityDatabase database = CityDatabase.getDatabase(application);
        cityDao = database.cityDao();

        // Инициализация сервиса погоды
        weatherService = new WeatherService();

        // Наблюдаем за списком городов
        cities = cityDao.getAllCities();
    }

    // Добавить город в БД
    public void addCity(String name) {
        City city = new City(name);
        executor.execute(() -> {
            cityDao.insert(city);
        });
    }

    // Удалить город из БД
    public void deleteCity(City city) {
        executor.execute(() -> {
            cityDao.delete(city);
        });
    }

    // Получить LiveData для отображения погоды
    public MutableLiveData<String> getWeatherInfo() {
        return weatherInfo;
    }
    public boolean isCityExists(String name) {
        return cityDao.cityExists(name);
    }
    public interface AddCityCallback {
        void onAdded();
        void onAlreadyExists();
    }

    public void checkCityAndAdd(String name, AddCityCallback callback) {
        executor.execute(() -> {
            if (cityDao.cityExists(name)) {
                callback.onAlreadyExists();
            } else {
                cityDao.insert(new City(name));
                callback.onAdded();
            }
        });
    }

    // Загрузить погоду для указанного города
    public void loadWeatherForCity(String cityName) {
        weatherInfo.postValue("Загрузка..."); // ← временный текст (скоро заменим на ProgressBar)

        weatherService.getWeather(cityName).enqueue(new retrofit2.Callback<WeatherResponse>() {
            @Override
            public void onResponse(retrofit2.Call<WeatherResponse> call,
                                   retrofit2.Response<WeatherResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    WeatherResponse w = response.body();
                    if (!w.days.isEmpty()) {
                        WeatherResponse.Day day = w.days.get(0);
                        String emoji = getWeatherEmoji(day.icon);
                        String info = emoji + " " + cityName + ": " + (int) day.temp + "°C";
                        weatherInfo.postValue(info);
                    } else {
                        weatherInfo.postValue("❓ Нет данных");
                    }
                } else {
                    weatherInfo.postValue("❌ Город не найден");
                }
            }

            @Override
            public void onFailure(retrofit2.Call<WeatherResponse> call, Throwable t) {
                weatherInfo.postValue("🌐 Ошибка сети");
            }
        });
    }

    public interface AddCityWithValidationCallback {
        void onSuccess();
        void onCityNotFound();
        void onAlreadyExists();
        void onNetworkError();
    }

    public void addCityIfValid(String cityName, AddCityWithValidationCallback callback) {
        // Сначала проверим, не добавлен ли уже
        executor.execute(() -> {
            if (cityDao.cityExists(cityName)) {
                new Handler(Looper.getMainLooper()).post(callback::onAlreadyExists);
                return;
            }

            // Затем проверим через API
            weatherService.checkIfCityExists(cityName, exists -> {
                if (exists) {
                    // Город существует — сохраняем в БД (в фоне!)
                    executor.execute(() -> {
                        cityDao.insert(new City(cityName));
                        new Handler(Looper.getMainLooper()).post(callback::onSuccess);
                    });
                } else {
                    new Handler(Looper.getMainLooper()).post(callback::onCityNotFound);
                }
            });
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