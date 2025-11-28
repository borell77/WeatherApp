package com.example.weatherapp;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.lifecycle.LiveData;
import java.util.List;

@Dao
public interface CityDao {
    @Query("SELECT * FROM cities ORDER BY name ASC")
    LiveData<List<City>> getAllCities();

    @Query("SELECT EXISTS(SELECT 1 FROM cities WHERE name = :name)")
    boolean cityExists(String name);
    @Insert
    void insert(City city);

    @Delete
    void delete(City city);
}