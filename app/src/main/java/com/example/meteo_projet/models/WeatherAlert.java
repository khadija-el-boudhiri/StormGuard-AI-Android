package com.example.meteo_projet.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Modèle de données : WeatherAlert
 * 
 * Rôle : Encapsule l'ensemble des informations d'une alerte météorologique (identifiant,
 * phénomène, niveau de gravité, description, région, créneau de validité et consignes de sécurité).
 * Implémente Serializable pour permettre le passage d'objets dans les Intents si nécessaire.
 */
public class WeatherAlert implements Serializable {
    private String id;
    private String phenomenon;
    private SeverityLevel severityLevel;
    private String title;
    private String description;
    private String region;
    private String publishTime;
    private String validPeriod;
    private String iconType;
    private boolean isRead;
    private List<String> precautions;

    public WeatherAlert(String id, String phenomenon, SeverityLevel severityLevel, String title, 
                        String description, String region, String publishTime, String validPeriod, 
                        String iconType, List<String> precautions) {
        this.id = id;
        this.phenomenon = phenomenon;
        this.severityLevel = severityLevel;
        this.title = title;
        this.description = description;
        this.region = region;
        this.publishTime = publishTime;
        this.validPeriod = validPeriod;
        this.iconType = iconType;
        this.isRead = false;
        this.precautions = precautions != null ? precautions : new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getPhenomenon() {
        return phenomenon;
    }

    public SeverityLevel getSeverityLevel() {
        return severityLevel;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getRegion() {
        return region;
    }

    public String getPublishTime() {
        return publishTime;
    }

    public String getValidPeriod() {
        return validPeriod;
    }

    public String getIconType() {
        return iconType;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

    public List<String> getPrecautions() {
        return precautions;
    }

    public boolean isCritical() {
        return severityLevel == SeverityLevel.EXTREME || severityLevel == SeverityLevel.SEVERE;
    }
}