package com.example.weatherapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

public class CityAdapter extends ListAdapter<City, CityAdapter.ViewHolder> {

    private final OnCityActionListener listener;

    public interface OnCityActionListener {
        void onShowWeather(City city);
        void onDelete(City city);
    }

    public CityAdapter(OnCityActionListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<City> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<City>() {
                @Override
                public boolean areItemsTheSame(@NonNull City oldItem, @NonNull City newItem) {
                    return oldItem.id == newItem.id;
                }

                @Override
                public boolean areContentsTheSame(@NonNull City oldItem, @NonNull City newItem) {
                    return oldItem.name.equals(newItem.name);
                }
            };

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_city, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        City city = getItem(position);
        holder.bind(city);
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView textName;
        Button buttonShow, buttonDelete;

        ViewHolder(View view) {
            super(view);
            textName = view.findViewById(R.id.textCityName);
            buttonShow = view.findViewById(R.id.buttonShowWeather);
            buttonDelete = view.findViewById(R.id.buttonDelete);
        }

        void bind(City city) {
            textName.setText(city.name);
            buttonShow.setOnClickListener(v -> listener.onShowWeather(city));
            buttonDelete.setOnClickListener(v -> listener.onDelete(city));
        }
    }
}