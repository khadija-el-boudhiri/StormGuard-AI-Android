package com.example.meteo_projet;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
public class RisquesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setContentView(R.layout.activity_risques);
        findViewById(R.id.carteVent).setOnClickListener(v -> {
            Intent intent = new Intent(RisquesActivity.this, DetailRisqueActivity.class);
            intent.putExtra("afficherVentFort", true);
            startActivity(intent);
        });

        findViewById(R.id.btnRetour).setOnClickListener(v -> finish());

        findViewById(R.id.carteGrele).setOnClickListener(v -> {
            android.content.Intent intent =
                    new android.content.Intent(this, DetailRisqueActivity.class);
            startActivity(intent);
        });
    }

    private void afficherRisque(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}