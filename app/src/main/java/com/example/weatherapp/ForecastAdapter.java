package com.example.weatherapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ForecastAdapter extends RecyclerView.Adapter<ForecastAdapter.ViewHolder> {

    private List<WeatherResponse.Day> forecast;

    public ForecastAdapter(List<WeatherResponse.Day> forecast) {
        this.forecast = forecast;
    }

    public void updateForecast(List<WeatherResponse.Day> newForecast) {
        this.forecast = newForecast;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_forecast, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        WeatherResponse.Day day = forecast.get(position);

        // Дата: "26 ноя"
        String dateStr = formatDate(day.datetime);
        holder.textDate.setText(dateStr);

        // Иконка
        holder.textIcon.setText(getWeatherEmoji(day.icon));

        // Температура: "12° / 5°"
        // Visual Crossing даёт только `temp` (средняя), но можно использовать `tempmax`/`tempmin`, если есть
        // В бесплатной версии их нет → покажем только `temp`
        int temp = (int) day.temp;
        holder.textTemp.setText(temp + "°");
    }

    private String formatDate(String dateStr) {
        try {
            Date date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dateStr);
            return new SimpleDateFormat("d MMM", Locale.getDefault()).format(date);
        } catch (Exception e) {
            return dateStr;
        }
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

    @Override
    public int getItemCount() {
        return forecast == null ? 0 : forecast.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textDate, textIcon, textTemp;

        ViewHolder(View itemView) {
            super(itemView);
            textDate = itemView.findViewById(R.id.textDate);
            textIcon = itemView.findViewById(R.id.textIcon);
            textTemp = itemView.findViewById(R.id.textTemp);
        }
    }
}