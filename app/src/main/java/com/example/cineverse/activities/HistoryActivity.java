package com.example.cineverse.activities;

import com.example.cineverse.R;
import com.example.cineverse.database.DbWorker;
import com.example.cineverse.database.HistoryDbHelper;
import com.example.cineverse.network.MovieApi;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.ImageView;
import android.widget.SimpleCursorAdapter;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class HistoryActivity extends AppCompatActivity {

    private MovieApi api;
    private HistoryDbHelper dbHelper;
    private SimpleCursorAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        setTitle(R.string.cv_history);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new HistoryDbHelper(this);
        ListView liste = findViewById(R.id.listHistory);
        liste.setEmptyView(findViewById(R.id.historyEmpty));

        // Relier les colonnes du Cursor aux TextView du layout.
        String[] from = {"title", "type_label", "visit_date", "poster"};
        int[] to = {R.id.historyTitle, R.id.historyType, R.id.historyDate, R.id.historyPoster};
        adapter = new SimpleCursorAdapter(this, R.layout.item_history,
                null, from, to, 0);
        // Pour l'image, réutiliser le chargeur d'affiches de la personne 1.
        api = new MovieApi(this);
        adapter.setViewBinder((view, cursor, column) -> {
            if (view.getId() == R.id.historyPoster) {
                ImageView image = (ImageView) view;
                LibraryMedia.poster(api, image,
                        cursor.getString(cursor.getColumnIndexOrThrow("type")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("media_id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("title")),
                        cursor.getString(column));
                return true;
            }
            return false; // TextView : liaison habituelle du SimpleCursorAdapter.
        });
        liste.setAdapter(adapter);

        // Un clic ouvre la fiche de la personne 1.
        liste.setOnItemClickListener((parent, view, position, id) -> {
            Cursor c = (Cursor) parent.getItemAtPosition(position);
            String type = c.getString(c.getColumnIndexOrThrow("type"));
            int mediaId = c.getInt(c.getColumnIndexOrThrow("media_id"));
            Intent intent = new Intent(this, DetailActivity.class);
            intent.putExtra(MediaContract.ID, mediaId);
            intent.putExtra(MediaContract.TYPE, type);
            startActivity(intent);
        });

        // Appui long : demander confirmation avant de supprimer.
        liste.setOnItemLongClickListener((parent, view, position, id) -> {
            Cursor c = (Cursor) parent.getItemAtPosition(position);
            String type = c.getString(c.getColumnIndexOrThrow("type"));
            int mediaId = c.getInt(c.getColumnIndexOrThrow("media_id"));
            new AlertDialog.Builder(this)
                    .setTitle(R.string.cv_confirm)
                    .setMessage(R.string.cv_delete_question)
                    .setPositiveButton(R.string.cv_yes, (dialog, which) -> {
                        DbWorker.EXECUTOR.execute(() -> {
                            try {
                                dbHelper.deleteVisit(type, mediaId);
                                runOnUiThread(() -> {
                                    if (!isDestroyed() && !isFinishing()) actualiserListe();
                                });
                            } catch (Exception e) {
                                afficherErreur();
                            }
                        });
                    })
                    .setNegativeButton(R.string.cv_cancel, null)
                    .show();
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        actualiserListe();
    }

    private void actualiserListe() {
        DbWorker.EXECUTOR.execute(() -> {
            try {
                Cursor nouveau = dbHelper.queryAll();
                nouveau.getCount(); // Lance la lecture sur le thread secondaire.
                runOnUiThread(() -> {
                    if (isDestroyed() || isFinishing()) {
                        nouveau.close();
                    } else {
                        adapter.changeCursor(nouveau);
                    }
                });
            } catch (Exception e) {
                afficherErreur();
            }
        });
    }

    private void afficherErreur() {
        runOnUiThread(() -> {
            if (!isDestroyed() && !isFinishing())
                Toast.makeText(this, R.string.cv_db_error, Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onDestroy() {
        api.cancel();
        adapter.changeCursor(null);
        // Fermer après les opérations déjà placées dans la file du DbWorker.
        DbWorker.EXECUTOR.execute(() -> dbHelper.close());
        super.onDestroy();
    }
}
