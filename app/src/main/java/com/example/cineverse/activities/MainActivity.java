package com.example.cineverse.activities;

import com.example.cineverse.R;
import com.example.cineverse.adapters.MediaAdapter;
import com.example.cineverse.models.MediaItem;
import com.example.cineverse.network.MovieApi;
import com.example.cineverse.network.NetworkReceiver;
import com.example.cineverse.network.NetworkUtils;
import android.content.*;
import android.net.ConnectivityManager;
import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import java.util.*;

public class MainActivity extends AppCompatActivity {
  private MovieApi api;
  private Team team;
  private Spinner spinner;
  private ListView list;
  private View header;
  private String type = "movie", prefs, query = "";
  private int version;
  private final NetworkReceiver receiver = new NetworkReceiver(this::network);

  @Override
  protected void onCreate(Bundle state) {
    getDelegate().setLocalNightMode(AppCompatDelegate.MODE_NIGHT_YES);
    super.onCreate(state);
    setContentView(R.layout.activity_main);
    api = new MovieApi(this);
    team = new Team(this);

    list = findViewById(R.id.list);
    header = getLayoutInflater().inflate(R.layout.featured, list, false);
    spinner = header.findViewById(R.id.spinner);
    list.addHeaderView(header, null, false);
    if (state != null) {
      type = state.getString("type", "movie");
      prefs = state.getString("prefs");
      query = state.getString("query", "");
    }
    Toolbar toolbar = findViewById(R.id.toolbar);
    setSupportActionBar(toolbar);
    getSupportActionBar().setDisplayShowTitleEnabled(false);
    findViewById(R.id.quickSearch).setOnClickListener(v -> team.open(this, "Search"));
    // Adaptateurs, pages 35 à 37 : distinguer sélection et menu déroulant.
    String[] categories = {"Films", "Séries"};
    ArrayAdapter<String> adapter =
        new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
    spinner.setAdapter(adapter);
    spinner.setSelection(type.equals("tv") ? 1 : 0);
    spinner.setOnItemSelectedListener(
        new AdapterView.OnItemSelectedListener() {
          public void onNothingSelected(AdapterView<?> p) {}

          public void onItemSelected(AdapterView<?> p, View v, int n, long id) {
            String selected = n == 0 ? "movie" : "tv";
            if (prefs != null && !type.equals(selected)) {
              type = selected;
              load("");
            }
          }
        });
    findViewById(R.id.retry).setOnClickListener(v -> load(query));
    findViewById(R.id.home).setOnClickListener(v -> load(""));
    findViewById(R.id.search).setOnClickListener(v -> team.open(this, "Search"));
    findViewById(R.id.favorites).setOnClickListener(v -> team.open(this, "Favorites"));
    findViewById(R.id.reviews).setOnClickListener(v -> team.open(this, "Reviews"));
    findViewById(R.id.history).setOnClickListener(v -> team.open(this, "History"));
    list.setOnItemClickListener((p, v, n, id) -> open((MediaItem) p.getItemAtPosition(n)));
  }

  // Menus, pages 9 et 10
  @Override
  public boolean onCreateOptionsMenu(Menu menu) {
    getMenuInflater().inflate(R.menu.menu_main, menu);
    return true;
  }

  @Override
  public boolean onOptionsItemSelected(MenuItem item) {
    if (item.getItemId() == R.id.preferences) {
      team.open(this, "Preferences");
      return true;
    }
    if (item.getItemId() == R.id.credits) {
      new AlertDialog.Builder(this)
          .setTitle("Crédits TMDB")
          .setMessage(
              "This product uses the TMDB API but is not endorsed or certified by TMDB.\n"
                  + "www.themoviedb.org")
          .setPositiveButton("Fermer", null)
          .show();
      return true;
    }
    return super.onOptionsItemSelected(item);
  }

  void open(MediaItem m) {
    startActivity(MediaContract.details(this, m));
  }

  @Override
  protected void onResume() {
    super.onResume();
    reload(false);
  }

  void reload(boolean force) {
    Team.run(
        this,
        team::getPreferences,
        p -> {
          if (force || !p.equals(prefs)) {
            prefs = p;
            type = p.startsWith("tv") ? "tv" : "movie";
            query = "";
            spinner.setSelection(type.equals("tv") ? 1 : 0);
          } else if (version > 0) return;
          load(query);
        });
  }

  private boolean matches(MediaItem m) {
    if (prefs == null) return false;
    boolean tv = MediaContract.TV.equals(m.type);
    for (String genre : prefs.substring(prefs.indexOf(':') + 1).split(",")) {
      int id;
      switch (genre) {
        case "Action": id = tv ? 10759 : 28; break;
        case "Comédie": id = 35; break;
        case "Drame": id = 18; break;
        case "Science-fiction": id = tv ? 10765 : 878; break;
        case "Thriller": if (tv) continue;
          id = 53; break;
        case "Animation": id = 16; break;
        default: continue;
      }
      if (m.genres.contains(id)) return true;
    }
    return false;
  }

  void load(String text) {
    query = text;
    int ticket = ++version;
    api.cancel();
    ((TextView) header.findViewById(R.id.section))
        .setText(text.isEmpty() ? (type.equals("tv") ? "Séries populaires" : "Films populaires") : "Résultats • " + text);
    list.setVisibility(View.GONE);
    header.findViewById(R.id.hero).setVisibility(View.GONE);
    findViewById(R.id.progress).setVisibility(View.VISIBLE);
    findViewById(R.id.retry).setVisibility(View.GONE);
    MovieApi.Result<List<MediaItem>> result =
        new MovieApi.Result<List<MediaItem>>() {
          public void success(List<MediaItem> items) {
            if (ticket != version) return;
            if (items.isEmpty()) {
              error("Aucun titre trouvé");
              return;
            }
            findViewById(R.id.progress).setVisibility(View.GONE);
            if (text.isEmpty()) items.sort((a, b) -> Boolean.compare(matches(b), matches(a)));
            MediaItem first = items.get(0);
            ((TextView) header.findViewById(R.id.title)).setText(first.heading());
            ((TextView) header.findViewById(R.id.score)).setText(first.score());
            api.backdrop(header.findViewById(R.id.backdrop), first);
            header.findViewById(R.id.hero).setVisibility(View.VISIBLE);
            header.findViewById(R.id.details).setOnClickListener(v -> open(first));
            boolean popular = text.isEmpty();
            int end = popular ? Math.min(9, items.size()) : 1;
            fillRow(R.id.firstRow, items.subList(1, end));
            header.findViewById(R.id.firstRowScroll).setVisibility(end > 1 ? View.VISIBLE : View.GONE);
            header.findViewById(R.id.secondTitle).setVisibility(View.GONE);
            header.findViewById(R.id.secondRowScroll).setVisibility(View.GONE);
            TextView more = header.findViewById(R.id.more);
            more.setVisibility(popular && end < items.size() ? View.VISIBLE : View.GONE);
            more.setText(type.equals("tv") ? "Autres séries" : "Autres films");
            list.setAdapter(new MediaAdapter(MainActivity.this, items.subList(end, items.size()), api));
            list.setSelection(0);
            if (popular && prefs != null && prefs.startsWith("all:")) loadOtherCategory(ticket);
            list.setVisibility(View.VISIBLE);
          }

          public void error(String msg) {
            if (ticket != version) return;
            findViewById(R.id.progress).setVisibility(View.GONE);
            Button retry = findViewById(R.id.retry);
            retry.setText(msg + " • Réessayer");
            retry.setVisibility(View.VISIBLE);
          }
        };
    if (text.isEmpty()) api.popular(type, result);
    else api.search(type, text, result);
  }

  private void fillRow(int rowId, List<MediaItem> items) {
    LinearLayout row = header.findViewById(rowId);
    row.removeAllViews();
    for (MediaItem m : items) {
      View tile = getLayoutInflater().inflate(R.layout.tile, row, false);
      ((TextView) tile.findViewById(R.id.title)).setText(m.title);
      TextView score = tile.findViewById(R.id.score);
      score.setText(m.vote < 0 ? "" : String.format(Locale.FRANCE, "★ %.1f", m.vote));
      api.poster(tile.findViewById(R.id.poster), m);
      tile.setOnClickListener(v -> open(m));
      row.addView(tile);
    }
    ((HorizontalScrollView) row.getParent()).scrollTo(0, 0);
  }

  private void loadOtherCategory(int ticket) {
    String other = type.equals("movie") ? "tv" : "movie";
    api.popular(other, new MovieApi.Result<List<MediaItem>>() {
      public void success(List<MediaItem> items) {
        if (ticket != version || items.isEmpty()) return;
        items.sort((a, b) -> Boolean.compare(matches(b), matches(a)));
        TextView title = header.findViewById(R.id.secondTitle);
        title.setText(other.equals("tv") ? "Séries populaires" : "Films populaires");
        title.setVisibility(View.VISIBLE);
        fillRow(R.id.secondRow, items.subList(0, Math.min(9, items.size())));
        header.findViewById(R.id.secondRowScroll).setVisibility(View.VISIBLE);
      }
      public void error(String message) {
        // La première catégorie reste utilisable si la seconde est indisponible.
      }
    });
  }

  private void network() {
    TextView banner = findViewById(R.id.banner);
    boolean online = NetworkUtils.online(this);
    banner.setText(
        (online ? "" : "Hors connexion  ") + (MovieApi.DEMO ? "Démo • Titres fictifs" : ""));
    banner.setVisibility(online && !MovieApi.DEMO ? View.GONE : View.VISIBLE);
  }

  @Override
  protected void onStart() {
    super.onStart();
    IntentFilter filter = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
    if (Build.VERSION.SDK_INT >= 33) registerReceiver(receiver, filter, RECEIVER_NOT_EXPORTED);
    else registerReceiver(receiver, filter);
    network();
  }

  @Override
  protected void onStop() {
    unregisterReceiver(receiver);
    super.onStop();
  }

  @Override
  protected void onSaveInstanceState(Bundle b) {
    super.onSaveInstanceState(b);
    b.putString("type", type);
    b.putString("prefs", prefs);
    b.putString("query", query);
  }

  @Override
  protected void onDestroy() {
    api.cancel();
    super.onDestroy();
  }
}
