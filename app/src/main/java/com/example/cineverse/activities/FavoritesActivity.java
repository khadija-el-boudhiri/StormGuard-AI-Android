package com.example.cineverse.activities;

import com.example.cineverse.R;
import com.example.cineverse.adapters.FavoriteAdapter;
import com.example.cineverse.database.AppDatabase;
import com.example.cineverse.database.FavoriteDao;
import com.example.cineverse.models.Favorite;
import com.example.cineverse.network.MovieApi;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;

public class FavoritesActivity extends AppCompatActivity {
    private FavoriteDao dao;
    private MovieApi api;
    private ListView list;
    private TextView empty, count;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        getDelegate().setLocalNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        Toolbar toolbar = findViewById(R.id.p2FavoritesToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Favoris");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        list = findViewById(R.id.p2FavoritesList);
        list.setItemsCanFocus(false);
        empty = findViewById(R.id.p2FavoritesEmpty);
        count = findViewById(R.id.p2FavoritesCount);
        progress = findViewById(R.id.p2FavoritesProgress);
        dao = AppDatabase.getInstance(this).favoriteDao();
        api = new MovieApi(this);

        list.setOnItemClickListener((parent, view, position, id) -> {
            Favorite item = (Favorite) parent.getItemAtPosition(position);
            startActivity(LibraryMedia.details(this, item.type, item.id));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        actualiserListe();
    }

    private void actualiserListe() {
        progress.setVisibility(View.VISIBLE);
        list.setEnabled(false);
        empty.setVisibility(View.GONE);
        Team.run(this, dao::getAll, items -> {
            progress.setVisibility(View.GONE);
            list.setAdapter(new FavoriteAdapter(this, items, api, this::confirmerRetrait));
            list.setEnabled(true);
            count.setText("Mes favoris (" + items.size() + ")");
            empty.setText("Aucun favori enregistré");
            empty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        }, () -> {
            progress.setVisibility(View.GONE);
            list.setEnabled(true);
            afficherErreurSiListeVide();
        });
    }

    private void confirmerRetrait(Favorite item) {
        new AlertDialog.Builder(this)
                .setTitle("Retirer des favoris ?")
                .setMessage(LibraryMedia.text(item.title))
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Retirer", (dialog, which) -> {
                    Team.run(this, () -> dao.delete(item), rows -> {
                        if (rows > 0) Toast.makeText(this, "Favori retiré", Toast.LENGTH_SHORT).show();
                        actualiserListe();
                    }, this::actualiserListe);
                }).show();
    }

    private void afficherErreurSiListeVide() {
        if (list.getAdapter() == null || list.getAdapter().isEmpty()) {
            empty.setText("Impossible de charger les favoris.");
            empty.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onDestroy() {
        if (api != null) api.cancel();
        super.onDestroy();
    }
}
