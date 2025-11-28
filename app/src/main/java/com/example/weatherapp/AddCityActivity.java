package com.example.weatherapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

public class AddCityActivity extends AppCompatActivity {

    private MainViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_city);

        EditText editText = findViewById(R.id.editTextCityName);
        Button saveButton = findViewById(R.id.buttonSaveCity);

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        saveButton.setOnClickListener(v -> {
            String name = editText.getText().toString().trim();

            if (name.isEmpty()) {
                editText.setError("Введите название города");
                editText.requestFocus();
                return;
            }

            viewModel.addCityIfValid(name, new MainViewModel.AddCityWithValidationCallback() {
                @Override
                public void onSuccess() {
                    Toast.makeText(AddCityActivity.this, "Город добавлен", Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onCityNotFound() {
                    editText.setError("Город не найден");
                    editText.requestFocus();
                }

                @Override
                public void onAlreadyExists() {
                    editText.setError("Город уже добавлен");
                    editText.requestFocus();
                }

                @Override
                public void onNetworkError() {
                    Toast.makeText(AddCityActivity.this, "Нет подключения к интернету", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}