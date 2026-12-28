package com.example.cineverse.models;

// Objet Java qui représente les préférences lues dans SQLite.
public class PreferencesData {
    public String contentType;
    public String genres;

    public PreferencesData(String contentType, String genres) {
        this.contentType = contentType;
        this.genres = genres;
    }

    // Vérifier si un genre fait partie des choix enregistrés.
    public boolean hasGenre(String genre) {
        String[] choix = genres.split(",");
        for (String g : choix) {
            if (g.equals(genre)) {
                return true;
            }
        }
        return false;
    }
}
