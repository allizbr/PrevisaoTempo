package com.example.previsaotempo;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class WeatherResponse {

    @SerializedName("results")
    private Results results;

    public Results getResults() {
        return results;
    }

    public static class Results {
        @SerializedName("city")
        private String city;

        @SerializedName("temp")
        private int temp;

        @SerializedName("description")
        private String description;

        @SerializedName("condition_slug")
        private String condition;

        @SerializedName("humidity")
        private int humidity;

        @SerializedName("wind_speedy")
        private String windSpeedy;

        @SerializedName("forecast")
        private List<Forecast> forecast;

        public String getCity() { return city; }
        public int getTemp() { return temp; }
        public String getDescription() { return description; }
        public String getCondition() { return condition; }
        public int getHumidity() { return humidity; }
        public String getWindSpeedy() { return windSpeedy; }
        public List<Forecast> getForecast() { return forecast; }
    }

    public static class Forecast {
        @SerializedName("date")
        private String date;

        @SerializedName("weekday")
        private String weekday;

        @SerializedName("max")
        private int max;

        @SerializedName("min")
        private int min;

        @SerializedName("description")
        private String description;

        @SerializedName("condition")
        private String condition;

        public String getDate() { return date; }
        public String getWeekday() { return weekday; }
        public int getMax() { return max; }
        public int getMin() { return min; }
        public String getDescription() { return description; }
        public String getCondition() { return condition; }
    }
}