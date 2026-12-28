package com.example.cineverse.activities;

import com.example.cineverse.R;
import com.example.cineverse.models.MediaItem;
import com.example.cineverse.network.MovieApi;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;

public class DetailActivity extends AppCompatActivity {
  private MovieApi api;
  private Team team;
  private MediaItem media;
  private boolean recorded, favorite;
  private int rating;

  @Override
  protected void onCreate(Bundle b) {
    getDelegate().setLocalNightMode(AppCompatDelegate.MODE_NIGHT_YES);
    super.onCreate(b);
    setContentView(R.layout.activity_detail);
    api = new MovieApi(this);
    team = new Team(this);
    recorded = b != null && b.getBoolean("recorded");
    Toolbar toolbar = findViewById(R.id.toolbar);
    setSupportActionBar(toolbar);
    ActionBar bar = getSupportActionBar();
    if (bar != null) {
      bar.setTitle("Détails");
      bar.setDisplayHomeAsUpEnabled(true);
    }
    findViewById(R.id.retry).setOnClickListener(v -> load());
    findViewById(R.id.share).setEnabled(false);
    findViewById(R.id.share)
        .setOnClickListener(
            v -> {
              String text =
                  media.heading()
                      + " • "
                      + media.label()
                      + (MovieApi.DEMO
                          ? " (démo)"
                          : "\nhttps://www.themoviedb.org/" + media.type + "/" + media.id);
              startActivity(
                  Intent.createChooser(
                      new Intent(Intent.ACTION_SEND)
                          .setType("text/plain")
                          .putExtra(Intent.EXTRA_TEXT, text),
                      "Partager"));
            });
    findViewById(R.id.rate).setOnClickListener(v -> team.rate(this, media, rating, this::refresh));
    findViewById(R.id.favorite)
        .setOnClickListener(
            v -> {
              if (favorite)
                new AlertDialog.Builder(this)
                    .setTitle("Retirer des favoris ?")
                    .setMessage(media.title)
                    .setNegativeButton("Annuler", null)
                    .setPositiveButton("Retirer", (d, n) -> save(false))
                    .show();
              else save(true);
            });
    load();
  }

  @Override
  public boolean onSupportNavigateUp() {
    finish();
    return true;
  }

  private void save(boolean value) {
    setActionEnabled(R.id.favorite, false);
    Team.run(
        this,
        () -> {
          team.setFavorite(media, value);
          return value;
        },
        ok -> refresh(), () -> setActionEnabled(R.id.favorite, true));
  }

  private void put(int id, String value) {
    TextView view = findViewById(id);
    view.setText(value);
    view.setVisibility(value.isEmpty() ? View.GONE : View.VISIBLE);
  }

  private void load() {
    int id = getIntent().getIntExtra(MediaContract.ID, -1);
    String type = getIntent().getStringExtra(MediaContract.TYPE);
    if (id <= 0 || !("movie".equals(type) || "tv".equals(type))) {
      Toast.makeText(this, "Titre invalide", Toast.LENGTH_SHORT).show();
      finish();
      return;
    }
    findViewById(R.id.retry).setVisibility(View.GONE);
    findViewById(R.id.progress).setVisibility(View.VISIBLE);
    api.details(
        type,
        id,
        new MovieApi.Result<MediaItem>() {
          public void success(MediaItem m) {
            media = m;
            findViewById(R.id.share).setEnabled(true);
            api.backdrop(findViewById(R.id.backdrop), m);
            put(R.id.title, m.heading());
            put(R.id.score, m.score());
            put(R.id.duration, (m.date.length() > 4 ? m.date + "\n" : "") + m.duration);
            put(R.id.summary, m.summary);
            findViewById(R.id.synopsis).setVisibility(m.summary.isEmpty() ? View.GONE : View.VISIBLE);
            api.poster(findViewById(R.id.poster), m);
            findViewById(R.id.progress).setVisibility(View.GONE);
            findViewById(R.id.contentPanel).setVisibility(View.VISIBLE);
            if (!recorded) {
              recorded = true;
              Team.run(
                  DetailActivity.this,
                  () -> {
                    team.recordVisit(m);
                    return true;
                  },
                  ok -> {});
            }
            refresh();
          }

          public void error(String message) {
            findViewById(R.id.progress).setVisibility(View.GONE);
            put(R.id.retry, message + " • Réessayer");
          }
        });
  }

  private void setActionEnabled(int id, boolean enabled) {
    View button = findViewById(id);
    button.setEnabled(enabled);
    button.setAlpha(enabled ? 1f : 0.45f);
  }

  private void refresh() {
    setActionEnabled(R.id.favorite, false);
    setActionEnabled(R.id.rate, false);
    if (media == null) return;
    Team.run(
        this,
        () -> new int[] {team.favorite(media) ? 1 : 0, team.rating(media)},
        state -> {
          favorite = state[0] == 1;
          rating = state[1];
          put(R.id.favorite, favorite ? "★ Retirer des favoris" : "☆ Ajouter aux favoris");
          setActionEnabled(R.id.favorite, true);
          setActionEnabled(R.id.rate, true);
          put(R.id.rate, rating > 0 ? "Modifier ma note" : "Noter");
          put(R.id.personal, rating > 0 ? "Ma note : " + rating + "/5" : "Ma note : non noté");
        });
  }

  @Override
  protected void onResume() {
    super.onResume();
    refresh();
  }

  @Override
  protected void onSaveInstanceState(Bundle b) {
    super.onSaveInstanceState(b);
    b.putBoolean("recorded", recorded);
  }

  @Override
  protected void onDestroy() {
    api.cancel();
    super.onDestroy();
  }
}
