package com.example.cineverse.activities;

import com.example.cineverse.database.AppDatabase;
import com.example.cineverse.database.DbWorker;
import com.example.cineverse.database.FavoriteDao;
import com.example.cineverse.database.HistoryDbHelper;
import com.example.cineverse.database.ReviewDao;
import com.example.cineverse.models.Favorite;
import com.example.cineverse.models.MediaItem;
import com.example.cineverse.models.PreferencesData;
import android.app.Activity;
import android.content.*;
import android.widget.*;
import java.util.concurrent.*;
import java.util.function.*;

// Seul point de raccordement aux classes de P2 et P3.
final class Team {
  private static AppDatabase db;
  private static HistoryDbHelper history;
  private final FavoriteDao favorites;
  private final ReviewDao reviews;

  Team(Context context) {
    Context app = context.getApplicationContext();
    if (db == null) {
      db = AppDatabase.getInstance(app);
      history = new HistoryDbHelper(app);
    }
    favorites = db.favoriteDao();
    reviews = db.reviewDao();
  }

  static <T> void run(Activity a, Callable<T> task, Consumer<T> done) {
    run(a, task, done, () -> {});
  }

  // Même executor ; la variante avec callback d'erreur réactive le formulaire.
  static <T> void run(Activity a, Callable<T> task, Consumer<T> done, Runnable failure) {
    DbWorker.EXECUTOR.execute(
        () -> {
          try {
            T result = task.call();
            a.runOnUiThread(
                () -> {
                  if (!a.isDestroyed() && !a.isFinishing()) done.accept(result);
                });
          } catch (Exception e) {
            a.runOnUiThread(
                () -> {
                  if (!a.isDestroyed() && !a.isFinishing()) {
                    Toast.makeText(a, "Accès aux données impossible", Toast.LENGTH_SHORT).show();
                    failure.run();
                  }
                });
          }
        });
  }

  String getPreferences() {
    PreferencesData p = history.getPreferences();
    return p.contentType + ":" + p.genres;
  }

  boolean favorite(MediaItem m) {
    return favorites.read(m.type, m.id) > 0;
  }

  int rating(MediaItem m) {
    return reviews.read(m.type, m.id);
  }

  void setFavorite(MediaItem m, boolean value) {
    Favorite f = new Favorite();
    f.type = m.type;
    f.id = m.id;
    f.title = m.title;
    f.poster = m.poster;
    if (value) favorites.insert(f);
    else favorites.delete(f);
  }

  void recordVisit(MediaItem m) {
    history.recordVisit(m.type, m.id, m.title, m.poster);
  }

  private Intent screen(Activity a, String name) {
    return new Intent().setClassName(a, a.getPackageName() + ".activities." + name + "Activity");
  }

  void rate(Activity a, MediaItem m, int current, Runnable refresh) {
    Intent i = LibraryMedia.rating(a, m.type, m.id, m.title, m.poster);
    a.startActivity(i);
  }

  void open(MainActivity a, String name) {
    a.startActivity(screen(a, name));
  }
}
