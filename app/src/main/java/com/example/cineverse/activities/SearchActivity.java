package com.example.cineverse.activities;

import com.example.cineverse.R;
import com.example.cineverse.adapters.MediaAdapter;
import com.example.cineverse.models.MediaItem;
import com.example.cineverse.network.MovieApi;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class SearchActivity extends AppCompatActivity {

    private EditText edtTitle;
    private Spinner spinnerType;
    private ListView liste;
    private ProgressBar progress;
    private TextView message;
    private Button btnRetry;

    // Classes communes fournies par la personne 1.
    private MovieApi api;
    private int version;
    private String dernierType, dernierTitre;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);
        setTitle(R.string.cv_search);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        edtTitle = findViewById(R.id.edtSearch);
        spinnerType = findViewById(R.id.spinnerSearchType);
        liste = findViewById(R.id.listSearch);
        progress = findViewById(R.id.searchProgress);
        message = findViewById(R.id.searchMessage);
        btnRetry = findViewById(R.id.btnSearchRetry);
        Button btnSearch = findViewById(R.id.btnSearch);

        String[] types = {"Films", "Séries"};
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, types);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(typeAdapter);

        api = new MovieApi(this);

        btnSearch.setOnClickListener(v -> {
            String texte = edtTitle.getText().toString().trim();
            if (texte.isEmpty()) {
                Toast.makeText(this, R.string.cv_empty_query, Toast.LENGTH_SHORT).show();
                return;
            }
            String type = spinnerType.getSelectedItemPosition() == 0 ? "movie" : "tv";
            rechercher(type, texte);
        });

        btnRetry.setOnClickListener(v -> rechercher(dernierType, dernierTitre));

        liste.setOnItemClickListener((parent, view, position, id) -> {
            MediaItem item = (MediaItem) parent.getItemAtPosition(position);
            startActivity(MediaContract.details(this, item));
            // Aucun ajout à l'historique ici : P1 le fait après succès de la fiche.
        });
    }

    private void rechercher(String type, String texte) {
        // Annuler l'ancienne requête si l'utilisateur en lance une nouvelle.
        version++;
        api.cancel();
        dernierType = type;
        dernierTitre = texte;
        liste.setAdapter(null);
        progress.setVisibility(View.VISIBLE);
        message.setText(R.string.cv_loading);
        btnRetry.setVisibility(View.GONE);

        int ticket = version;
        api.search(type, texte, new MovieApi.Result<List<MediaItem>>() {
            public void success(List<MediaItem> resultats) {
                if (ticket != version) return;
                progress.setVisibility(View.GONE);
                if (resultats.isEmpty()) {
                    message.setText(R.string.cv_no_results);
                } else {
                    message.setText(R.string.cv_results);
                    liste.setAdapter(new MediaAdapter(SearchActivity.this, resultats, api));
                }
            }

            public void error(String erreur) {
                if (ticket != version) return;
                progress.setVisibility(View.GONE);
                message.setText(R.string.cv_search_error);
                btnRetry.setVisibility(View.VISIBLE);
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
        version++;
        api.cancel();
        super.onDestroy();
    }
}
