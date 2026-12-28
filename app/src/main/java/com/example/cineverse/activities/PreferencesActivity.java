package com.example.cineverse.activities;

import com.example.cineverse.R;
import com.example.cineverse.database.DbWorker;
import com.example.cineverse.database.HistoryDbHelper;
import com.example.cineverse.models.PreferencesData;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class PreferencesActivity extends AppCompatActivity {

    private HistoryDbHelper dbHelper;
    private RadioGroup radioType;
    private CheckBox[] cases;
    private Button btnSave, btnReset;
    // Les mêmes noms de genres seront utilisés par MainActivity (P1).
    private final String[] genres = {
            "Action", "Comédie", "Drame", "Science-fiction", "Thriller", "Animation"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_preferences);
        setTitle(R.string.cv_preferences);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new HistoryDbHelper(this);
        radioType = findViewById(R.id.radioType);
        cases = new CheckBox[]{
                findViewById(R.id.cbAction),
                findViewById(R.id.cbComedy),
                findViewById(R.id.cbDrama),
                findViewById(R.id.cbSciFi),
                findViewById(R.id.cbThriller),
                findViewById(R.id.cbAnimation)
        };
        btnSave = findViewById(R.id.btnSavePreferences);
        btnReset = findViewById(R.id.btnResetPreferences);

        btnSave.setOnClickListener(v -> enregistrer());
        btnReset.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.cv_confirm)
                    .setMessage(R.string.cv_reset_question)
                    .setPositiveButton(R.string.cv_yes, (dialog, which) -> reinitialiser())
                    .setNegativeButton(R.string.cv_cancel, null)
                    .show();
        });

        // Restaurer les choix précédemment enregistrés dans SQLite.
        activerFormulaire(false);
        DbWorker.EXECUTOR.execute(() -> {
            try {
                PreferencesData data = dbHelper.getPreferences();
                runOnUiThread(() -> {
                    if (!isDestroyed() && !isFinishing()) {
                        afficherChoix(data);
                        activerFormulaire(true);
                    }
                });
            } catch (Exception e) {
                afficherErreur();
            }
        });
    }

    private void afficherChoix(PreferencesData data) {
        if (data.contentType.equals("movie")) {
            radioType.check(R.id.radioMovie);
        } else if (data.contentType.equals("tv")) {
            radioType.check(R.id.radioTv);
        } else {
            radioType.check(R.id.radioAll);
        }
        for (int i = 0; i < cases.length; i++) {
            cases[i].setChecked(data.hasGenre(genres[i]));
        }
    }

    private String lireType() {
        int id = radioType.getCheckedRadioButtonId();
        if (id == R.id.radioMovie) return "movie";
        if (id == R.id.radioTv) return "tv";
        return "all";
    }

    private String lireGenres() {
        String resultat = "";
        for (int i = 0; i < cases.length; i++) {
            if (cases[i].isChecked()) {
                if (!resultat.isEmpty()) resultat += ",";
                resultat += genres[i];
            }
        }
        return resultat;
    }

    private void enregistrer() {
        String type = lireType();
        String choix = lireGenres();
        activerFormulaire(false);

        DbWorker.EXECUTOR.execute(() -> {
            try {
                dbHelper.savePreferences(type, choix);
                runOnUiThread(() -> {
                    if (!isDestroyed() && !isFinishing()) {
                        Toast.makeText(this, R.string.cv_saved, Toast.LENGTH_SHORT).show();
                        finish();
                    }
                });
            } catch (Exception e) {
                afficherErreur();
            }
        });
    }

    private void reinitialiser() {
        activerFormulaire(false);
        DbWorker.EXECUTOR.execute(() -> {
            try {
                dbHelper.resetPreferences();
                runOnUiThread(() -> {
                    if (!isDestroyed() && !isFinishing()) {
                        afficherChoix(new PreferencesData("all", ""));
                        activerFormulaire(true);
                    }
                });
            } catch (Exception e) {
                afficherErreur();
            }
        });
    }

    private void activerFormulaire(boolean actif) {
        for (int i = 0; i < radioType.getChildCount(); i++) {
            radioType.getChildAt(i).setEnabled(actif);
        }
        for (CheckBox c : cases) c.setEnabled(actif);
        btnSave.setEnabled(actif);
        btnReset.setEnabled(actif);
    }

    private void afficherErreur() {
        runOnUiThread(() -> {
            if (!isDestroyed() && !isFinishing()) {
                activerFormulaire(true);
                Toast.makeText(this, R.string.cv_db_error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onDestroy() {
        DbWorker.EXECUTOR.execute(() -> dbHelper.close());
        super.onDestroy();
    }
}
