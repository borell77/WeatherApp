package com.example.weatherapp;

import java.util.List;

public class WeatherResponse {
    public List<Day> days;

    public static class Day {
        public String datetime;
        public double temp;
        public String icon;
        public String conditions;
    }
}