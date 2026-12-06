package com.example.meteo_projet;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Activity : ProfilActivity (Redirection vers le profil unifié StormGuard AI)
 * 
 * Rôle : Assure la compatibilité avec le code de l'équipe tout en redirigeant 
 * vers l'activité de profil unifiée (com.example.meteo_projet.activities.ProfileActivity).
 */
public class ProfilActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        Intent intent = new Intent(this, com.example.meteo_projet.activities.ProfileActivity.class);
        startActivity(intent);
        finish();
    }
}