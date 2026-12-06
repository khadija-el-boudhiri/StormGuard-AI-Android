package com.example.meteo_projet;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.meteo_projet.activities.AiAssistantActivity;
import com.example.meteo_projet.activities.WeatherAlertsActivity;

/**
 * Activity : AccueilActivity
 * 
 * Rôle : Tableau de bord principal de l'application unifiée.
 * Affiche la météo en cours, la zone géographique, les prévisions horaires
 * et la barre de navigation inférieure permettant d'accéder aux Risques, au Centre d'Alertes,
 * aux Favoris et à l'Assistant IA.
 */
public class AccueilActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_accueil);

        TextView txtZone = findViewById(R.id.txtZone);
        TextView txtPreferences = findViewById(R.id.txtPreferences);

        Intent recu = getIntent();
        String etat = recu.getStringExtra("etat");
        String ville = recu.getStringExtra("ville");
        boolean nws = recu.getBooleanExtra("nws", false);
        boolean ia = recu.getBooleanExtra("ia", false);

        if (ville != null && etat != null) {
            txtZone.setText(ville + ", " + etat);
        } else {
            txtZone.setText("Dallas, Texas");
        }

        txtPreferences.setText("NWS : " + (nws ? "oui" : "non") + "   |   IA : " + (ia ? "oui" : "non"));

        // Connexion du bouton "Alertes" vers le Centre d'Alertes StormGuard AI (WeatherAlertsActivity)
        findViewById(R.id.navAlertes).setOnClickListener(v -> {
            Intent intent = new Intent(AccueilActivity.this, WeatherAlertsActivity.class);
            startActivity(intent);
        });
    }

    public void ouvrirRisques(View view) {
        startActivity(new Intent(this, RisquesActivity.class));
    }

    public void ouvrirFavoris(View view) {
        startActivity(new Intent(this, FavorisActivity.class));
    }

    public void ouvrirAssistant(View view) {
        // Connexion du bouton "Assistant" vers l'Assistant IA StormGuard AI (AiAssistantActivity)
        Intent intent = new Intent(this, AiAssistantActivity.class);
        startActivity(intent);
    }
}