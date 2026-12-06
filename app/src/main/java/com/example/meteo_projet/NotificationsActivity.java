package com.example.meteo_projet;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class NotificationsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        Intent intentRecu = getIntent();
        String nom = intentRecu.getStringExtra("nom");
        String prenom = intentRecu.getStringExtra("prenom");
        String etat = intentRecu.getStringExtra("etat");
        String ville = intentRecu.getStringExtra("ville");

        CheckBox chkNWS = findViewById(R.id.checkNws);
        CheckBox chkIA = findViewById(R.id.checkIa);
        Button btnValider = findViewById(R.id.btnValider);
        Button btnIgnorer = findViewById(R.id.btnIgnorer);

        btnValider.setOnClickListener(v -> {
            boolean nws = chkNWS != null && chkNWS.isChecked();
            boolean ia = chkIA != null && chkIA.isChecked();

            Toast.makeText(this, "Préférences enregistrées", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(NotificationsActivity.this, AccueilActivity.class);
            intent.putExtra("nom", nom);
            intent.putExtra("prenom", prenom);
            intent.putExtra("etat", etat);
            intent.putExtra("ville", ville);
            intent.putExtra("nws", nws);
            intent.putExtra("ia", ia);
            startActivity(intent);
            finish();
        });

        if (btnIgnorer != null) {
            btnIgnorer.setOnClickListener(v -> {
                Intent intent = new Intent(NotificationsActivity.this, AccueilActivity.class);
                intent.putExtra("nom", nom);
                intent.putExtra("prenom", prenom);
                intent.putExtra("etat", etat);
                intent.putExtra("ville", ville);
                startActivity(intent);
                finish();
            });
        }
    }
}