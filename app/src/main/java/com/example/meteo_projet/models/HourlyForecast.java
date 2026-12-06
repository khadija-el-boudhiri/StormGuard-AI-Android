package com.example.meteo_projet.models;

import java.io.Serializable;

public class HourlyForecast implements Serializable {
    private String time;
    private String phenomenon;
    private String intensity;
    private SeverityLevel riskLevel;
    private String temperature;
    private String iconType;

    public HourlyForecast(String time, String phenomenon, String intensity, SeverityLevel riskLevel, String temperature, String iconType) {
        this.time = time;
        this.phenomenon = phenomenon;
        this.intensity = intensity;
        this.riskLevel = riskLevel;
        this.temperature = temperature;
        this.iconType = iconType;
    }

    public String getTime() {
        return time;
    }

    public String getPhenomenon() {
        return phenomenon;
    }

    public String getIntensity() {
        return intensity;
    }

    public SeverityLevel getRiskLevel() {
        return riskLevel;
    }

    public String getTemperature() {
        return temperature;
    }

    public String getIconType() {
        return iconType;
    }
}