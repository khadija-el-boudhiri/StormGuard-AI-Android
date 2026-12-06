package com.example.meteo_projet;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Activity : MainActivity
 * 
 * Rôle : Point d'entrée unique (Launcher) de l'application intégrée StormGuard AI.
 * Redirige immédiatement vers l'écran de connexion/paramétrage initial (ConnexionActivity).
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        Intent intent = new Intent(this, ConnexionActivity.class);
        startActivity(intent);
        finish();
    }
}