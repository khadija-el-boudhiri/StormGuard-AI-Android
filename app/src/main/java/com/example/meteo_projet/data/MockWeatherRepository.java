package com.example.meteo_projet.data;

import com.example.meteo_projet.models.HourlyForecast;
import com.example.meteo_projet.models.SeverityLevel;
import com.example.meteo_projet.models.WeatherAlert;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MockWeatherRepository {
    private static MockWeatherRepository instance;
    private final List<WeatherAlert> alertList;
    private final Map<String, List<HourlyForecast>> hourlyForecastsMap;

    private MockWeatherRepository() {
        alertList = new ArrayList<>();
        hourlyForecastsMap = new HashMap<>();

        initMockData();
    }

    public static synchronized MockWeatherRepository getInstance() {
        if (instance == null) {
            instance = new MockWeatherRepository();
        }
        return instance;
    }

    private void initMockData() {
        // Critical Alert (Image 2 matching)
        WeatherAlert severeThunderstorm = new WeatherAlert(
                "alert_001",
                "Severe Thunderstorm Warning",
                SeverityLevel.SEVERE,
                "Severe Thunderstorm Warning",
                "Orages violents en cours ou imminents, avec rafales destructrices, forte pluie et risque de grêle.",
                "Dallas County",
                "14:00",
                "14:00 - 19:00",
                "warning",
                Arrays.asList(
                        "Mettez-vous immédiatement à l'abri à l'intérieur d'un bâtiment solide.",
                        "Éloignez-vous des fenêtres, portes et murs extérieurs.",
                        "Évitez les appareils électriques et les lignes à haute tension.",
                        "Ne conduisez pas dans les zones inondées ou très exposées au vent."
                )
        );

        WeatherAlert flashFlood = new WeatherAlert(
                "alert_002",
                "Flash Flood Watch",
                SeverityLevel.MODERATE,
                "Flash Flood Watch",
                "Des pluies torrentielles peuvent provoquer des ruissellements soudains et dangereux.",
                "Dallas County",
                "15:00",
                "15:00 - 23:00",
                "wave",
                Arrays.asList(
                        "Surveillez les voies d'eau et les cours d'eau locaux.",
                        "Ne traversez jamais une route submergée en voiture.",
                        "Préparez une trousse d'urgence en cas d'évacuation préventive."
                )
        );

        WeatherAlert weatherUpdate = new WeatherAlert(
                "alert_003",
                "Weather Update",
                SeverityLevel.MINOR,
                "Weather Update",
                "Passage d'un front instable apportant des rafales modérées et de légères averses.",
                "Dallas, Texas",
                "19:00",
                "19:00 - 22:00",
                "cloud",
                Arrays.asList(
                        "Prévoyez un vêtement imperméable pour vos déplacements.",
                        "Sécurisez les objets légers dans votre jardin ou balcon."
                )
        );

        WeatherAlert tornadoWarning = new WeatherAlert(
                "alert_004",
                "Tornado Warning",
                SeverityLevel.EXTREME,
                "Tornado Warning",
                "Rotation suspectée au radar. Risque imminent de formation de tornade.",
                "Tarrant County",
                "16:30",
                "16:30 - 17:45",
                "warning",
                Arrays.asList(
                        "Refugiez-vous immédiatement au sous-sol ou dans une pièce centrale sans fenêtre.",
                        "Protégez votre tête avec une couverture ou un casque."
                )
        );

        alertList.add(severeThunderstorm);
        alertList.add(flashFlood);
        alertList.add(weatherUpdate);
        alertList.add(tornadoWarning);

        // 6-Hour Forecast Timeline for alert_001
        List<HourlyForecast> forecast001 = Arrays.asList(
                new HourlyForecast("14:00", "Thunderstorm", "Moderate", SeverityLevel.MODERATE, "26°C", "cloud"),
                new HourlyForecast("15:00", "Thunderstorm", "Severe", SeverityLevel.SEVERE, "24°C", "cloud_lightning"),
                new HourlyForecast("16:00", "Thunderstorm", "Extreme", SeverityLevel.EXTREME, "22°C", "warning"),
                new HourlyForecast("17:00", "Thunderstorm", "Severe", SeverityLevel.SEVERE, "21°C", "cloud_lightning"),
                new HourlyForecast("18:00", "Thunderstorm", "Moderate", SeverityLevel.MODERATE, "20°C", "cloud"),
                new HourlyForecast("19:00", "Thunderstorm", "Weak", SeverityLevel.MINOR, "19°C", "cloud")
        );
        hourlyForecastsMap.put("alert_001", forecast001);

        // Timeline for alert_002
        List<HourlyForecast> forecast002 = Arrays.asList(
                new HourlyForecast("15:00", "Heavy Rain", "Moderate", SeverityLevel.MODERATE, "23°C", "cloud"),
                new HourlyForecast("16:00", "Torrential Rain", "Severe", SeverityLevel.SEVERE, "22°C", "wave"),
                new HourlyForecast("17:00", "Flash Flood Risk", "Severe", SeverityLevel.SEVERE, "21°C", "wave"),
                new HourlyForecast("18:00", "Torrential Rain", "Moderate", SeverityLevel.MODERATE, "21°C", "wave"),
                new HourlyForecast("19:00", "Moderate Rain", "Minor", SeverityLevel.MINOR, "20°C", "cloud"),
                new HourlyForecast("20:00", "Light Drizzle", "Weak", SeverityLevel.MINOR, "20°C", "cloud")
        );
        hourlyForecastsMap.put("alert_002", forecast002);
    }

    public List<WeatherAlert> getAllAlerts() {
        return new ArrayList<>(alertList);
    }

    public WeatherAlert getCriticalAlert() {
        for (WeatherAlert alert : alertList) {
            if (alert.isCritical()) {
                return alert;
            }
        }
        return alertList.get(0);
    }

    public List<WeatherAlert> getNormalAlerts() {
        List<WeatherAlert> normalList = new ArrayList<>();
        WeatherAlert critical = getCriticalAlert();
        for (WeatherAlert alert : alertList) {
            if (!alert.getId().equals(critical.getId())) {
                normalList.add(alert);
            }
        }
        return normalList;
    }

    public WeatherAlert getAlertById(String id) {
        if (id == null) return getCriticalAlert();
        for (WeatherAlert alert : alertList) {
            if (alert.getId().equals(id)) {
                return alert;
            }
        }
        return getCriticalAlert();
    }

    public List<HourlyForecast> getHourlyForecastsForAlert(String alertId) {
        if (hourlyForecastsMap.containsKey(alertId)) {
            return hourlyForecastsMap.get(alertId);
        }
        return hourlyForecastsMap.get("alert_001");
    }
}