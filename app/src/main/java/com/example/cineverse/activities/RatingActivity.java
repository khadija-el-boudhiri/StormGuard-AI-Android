package com.example.cineverse.activities;

import com.example.cineverse.R;
import com.example.cineverse.database.AppDatabase;
import com.example.cineverse.database.ReviewDao;
import com.example.cineverse.models.Review;
import com.example.cineverse.network.MovieApi;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;

public class RatingActivity extends AppCompatActivity {
    private ReviewDao dao;
    private MovieApi api;
    private int mediaId, initialRating;
    private String mediaType, title, poster, initialComment = "";
    private RatingBar ratingBar;
    private EditText comment;
    private Button save;
    private ProgressBar progress;
    private boolean ready, saving;

    @Override
    protected void onCreate(Bundle state) {
        getDelegate().setLocalNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        super.onCreate(state);
        setContentView(R.layout.activity_rating);

        Toolbar toolbar = findViewById(R.id.p2RatingToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Mon évaluation");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        ratingBar = findViewById(R.id.p2RatingStars);
        comment = findViewById(R.id.p2RatingComment);
        save = findViewById(R.id.p2RatingSave);
        progress = findViewById(R.id.p2RatingProgress);
        Button retry = findViewById(R.id.p2RatingRetry);

        // Récupération des données transmises par DetailActivity ou ReviewsActivity.
        mediaId = getIntent().getIntExtra(MediaContract.ID, -1);
        mediaType = getIntent().getStringExtra(MediaContract.TYPE);
        title = LibraryMedia.text(getIntent().getStringExtra(LibraryMedia.TITLE));
        poster = LibraryMedia.text(getIntent().getStringExtra(LibraryMedia.POSTER));
        if (!LibraryMedia.valid(mediaType, mediaId)) {
            Toast.makeText(this, "Titre invalide", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        dao = AppDatabase.getInstance(this).reviewDao();
        api = new MovieApi(this);
        setFormEnabled(false);
        save.setOnClickListener(v -> enregistrer());
        retry.setOnClickListener(v -> charger(null));
        charger(state);
    }

    private void charger(Bundle state) {
        progress.setVisibility(View.VISIBLE);
        findViewById(R.id.p2RatingRetry).setVisibility(View.GONE);
        Team.run(this, () -> dao.getByKey(mediaType, mediaId), existing -> {
            progress.setVisibility(View.GONE);
            if (existing != null) {
                if (title.isEmpty()) title = LibraryMedia.text(existing.title);
                if (poster.isEmpty()) poster = LibraryMedia.text(existing.poster);
                initialRating = existing.rating;
                initialComment = LibraryMedia.text(existing.comment);
            }
            if (title.trim().isEmpty()) {
                Toast.makeText(this, "Informations du titre manquantes", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            ((TextView) findViewById(R.id.p2RatingTitle)).setText(title);
            ((TextView) findViewById(R.id.p2RatingType)).setText(LibraryMedia.label(mediaType));
            LibraryMedia.poster(api, findViewById(R.id.p2RatingPoster),
                    mediaType, mediaId, title, poster);
            ratingBar.setRating(initialRating);
            comment.setText(initialComment);
            // Restauration du brouillon en cas de rotation.
            if (state != null && state.getBoolean("draft")) {
                ratingBar.setRating(state.getInt("draftNote"));
                comment.setText(state.getString("draftComment", ""));
            }
            ready = true;
            setFormEnabled(true);
        }, () -> {
            progress.setVisibility(View.GONE);
            findViewById(R.id.p2RatingRetry).setVisibility(View.VISIBLE);
        });
    }

    private void enregistrer() {
        if (!ready || saving) return;
        int note = (int) ratingBar.getRating();
        String avis = comment.getText().toString().trim();
        if (note < 1 || note > 5) {
            Toast.makeText(this, "Choisis une note de 1 à 5", Toast.LENGTH_SHORT).show();
            return;
        }
        saving = true;
        setFormEnabled(false);
        progress.setVisibility(View.VISIBLE);

        // Comme le TP : fabriquer un objet, puis appeler insert ou update.
        Review item = new Review();
        item.type = mediaType;
        item.id = mediaId;
        item.title = title;
        item.poster = poster;
        item.rating = note;
        item.comment = avis;
        item.updatedAt = System.currentTimeMillis();

        Team.run(this, () -> {
            if (dao.getByKey(item.type, item.id) == null) dao.insert(item);
            else dao.update(item);
            return true;
        }, ok -> {
            saving = false;
            initialRating = note;
            initialComment = avis;
            Toast.makeText(this, "Évaluation enregistrée", Toast.LENGTH_SHORT).show();
            finish(); // L'écran précédent recharge Room dans onResume().
        }, () -> {
            saving = false;
            progress.setVisibility(View.GONE);
            setFormEnabled(true);
        });
    }

    private void setFormEnabled(boolean enabled) {
        ratingBar.setEnabled(enabled);
        comment.setEnabled(enabled);
        save.setEnabled(enabled);
    }

    private void demanderRetour() {
        if (saving) return;
        boolean changed = ready && ((int) ratingBar.getRating() != initialRating
                || !comment.getText().toString().trim().equals(initialComment));
        if (changed) {
            new AlertDialog.Builder(this)
                    .setTitle("Abandonner les modifications ?")
                    .setMessage("Les modifications non enregistrées seront perdues.")
                    .setNegativeButton("Continuer", null)
                    .setPositiveButton("Abandonner", (d, w) -> finish())
                    .show();
        } else finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        demanderRetour();
        return true;
    }

    @Override
    public void onBackPressed() {
        demanderRetour();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        if (ready && !saving) {
            out.putBoolean("draft", true);
            out.putInt("draftNote", (int) ratingBar.getRating());
            out.putString("draftComment", comment.getText().toString());
        }
    }

    @Override
    protected void onDestroy() {
        if (api != null) api.cancel();
        super.onDestroy();
    }
}
