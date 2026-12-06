package com.example.meteo_projet.services;

import com.example.meteo_projet.models.WeatherAlert;

public class AiAssistantService {

    public interface AiResponseCallback {
        void onResponse(String answer);
    }

    public static void generateResponse(String question, WeatherAlert followedAlert, AiResponseCallback callback) {
        String query = question.toLowerCase().trim();
        String response;

        if (query.contains("intensifier") || query.contains("plus fort") || query.contains("stronger")) {
            response = "Dans ce scénario simulé, le risque atteint son maximum vers 16:00, puis diminue progressivement.";
        } else if (query.contains("précaution") || query.contains("consigne") || query.contains("se protéger") || query.contains("faire")) {
            if (followedAlert != null && followedAlert.getPrecautions() != null && !followedAlert.getPrecautions().isEmpty()) {
                StringBuilder sb = new StringBuilder("Consultez les consignes officielles et évitez les déplacements non essentiels.\n\nPrécautions clés :\n");
                for (String p : followedAlert.getPrecautions()) {
                    sb.append("• ").append(p).append("\n");
                }
                response = sb.toString().trim();
            } else {
                response = "Consultez les consignes officielles et évitez les déplacements non essentiels.";
            }
        } else if (query.contains("prévision") || query.contains("6 h") || query.contains("6h") || query.contains("forecast")) {
            response = "Prévisions simulées 6h : Risque modéré à 14:00, pic sévère entre 15:00 et 17:00, retour au calme progressif après 18:00.";
        } else if (query.contains("différence") || query.contains("watch") || query.contains("warning")) {
            response = "Une 'Watch' signifie que les conditions sont propices au phénomène. Un 'Warning' indique que le danger est imminent ou déjà observé.";
        } else if (query.contains("comprendre") || query.contains("explication") || query.contains("signifie")) {
            response = "L'alerte '" + (followedAlert != null ? followedAlert.getTitle() : "Severe Thunderstorm Warning") + "' signale un phénomène météorologique dangereux pouvant causer des dégâts matériels ou menacer la sécurité.";
        } else {
            response = "En mode démonstration, je peux analyser l'alerte active '" + 
                    (followedAlert != null ? followedAlert.getTitle() : "Dallas, Texas") + 
                    "'. Posez une question sur les prévisions, l'évolution ou les consignes.";
        }

        // Simulate short AI thinking latency (400ms)
        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> callback.onResponse(response), 400);
    }
}