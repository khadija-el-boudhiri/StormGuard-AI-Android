package com.example.meteo_projet;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ConnexionActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_connexion);

        EditText editNom = findViewById(R.id.editNom);
        EditText editPrenom = findViewById(R.id.editPrenom);
        EditText editVille = findViewById(R.id.editVille);
        Spinner spinnerEtat = findViewById(R.id.spinnerEtat);
        Button btnContinuer = findViewById(R.id.btnContinuer);

        String[] etats = {
                "Choisir un État", "Alabama", "Alaska", "Arizona",
                "Arkansas", "California", "Colorado", "Connecticut",
                "Delaware", "Florida", "Georgia", "Hawaii",
                "Idaho", "Illinois", "Indiana", "Iowa",
                "Kansas", "Kentucky", "Louisiana", "Maine",
                "Maryland", "Massachusetts", "Michigan", "Minnesota",
                "Mississippi", "Missouri", "Montana", "Nebraska",
                "Nevada", "New Hampshire", "New Jersey", "New Mexico",
                "New York", "North Carolina", "North Dakota", "Ohio",
                "Oklahoma", "Oregon", "Pennsylvania", "Rhode Island",
                "South Carolina", "South Dakota", "Tennessee", "Texas",
                "Utah", "Vermont", "Virginia", "Washington",
                "West Virginia", "Wisconsin", "Wyoming"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, R.layout.ligne_etat, etats);
        adapter.setDropDownViewResource(R.layout.ligne_etat);
        spinnerEtat.setAdapter(adapter);

        btnContinuer.setOnClickListener(v -> {
            String nom = editNom.getText().toString().trim();
            String prenom = editPrenom.getText().toString().trim();
            String ville = editVille.getText().toString().trim();
            String etat = spinnerEtat.getSelectedItem().toString();

            if (nom.isEmpty() || prenom.isEmpty() || ville.isEmpty()
                    || etat.equals("Choisir un État")) {
                Toast.makeText(this, "Veuillez remplir tous les champs",
                        Toast.LENGTH_SHORT).show();
            } else {
                Intent intent = new Intent(ConnexionActivity.this,
                        NotificationsActivity.class);
                intent.putExtra("nom", nom);
                intent.putExtra("prenom", prenom);
                intent.putExtra("etat", etat);
                intent.putExtra("ville", ville);
                startActivity(intent);
            }
        });
    }
}