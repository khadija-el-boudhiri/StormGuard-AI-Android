package com.example.meteo_projet.models;

import com.example.meteo_projet.R;

/**
 * Enumération : SeverityLevel
 * 
 * Rôle : Représente les niveaux de gravité des alertes météorologiques (EXTREME, SEVERE, MODERATE, MINOR).
 * Associé à chaque niveau : le libellé d'affichage, le nom anglais, la couleur de texte et le drawable de badge.
 */
public enum SeverityLevel {
    EXTREME("ALERTE EXTRÊME", "Extreme", R.color.severity_extreme_text, R.drawable.bg_card_severe),
    SEVERE("ALERTE SÉVÈRE", "Severe", R.color.severity_severe_text, R.drawable.bg_card_severe),
    MODERATE("Modérée", "Moderate", R.color.severity_moderate_text, R.drawable.bg_badge_moderate),
    MINOR("Mineure", "Minor", R.color.severity_minor_text, R.drawable.bg_badge_minor);

    private final String displayLabel;
    private final String englishName;
    private final int colorResId;
    private final int drawableResId;

    SeverityLevel(String displayLabel, String englishName, int colorResId, int drawableResId) {
        this.displayLabel = displayLabel;
        this.englishName = englishName;
        this.colorResId = colorResId;
        this.drawableResId = drawableResId;
    }

    public String getDisplayLabel() {
        return displayLabel;
    }

    public String getEnglishName() {
        return englishName;
    }

    public int getColorResId() {
        return colorResId;
    }

    public int getDrawableResId() {
        return drawableResId;
    }
}