package com.example.cineverse.network;

import com.example.cineverse.BuildConfig;
import com.example.cineverse.R;
import com.example.cineverse.models.MediaItem;
import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.widget.ImageView;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import java.util.*;
import org.json.*;

public final class MovieApi {
  public static final boolean DEMO = BuildConfig.TMDB_API_KEY.isEmpty();
  private static RequestQueue queue;
  private final Object tag = new Object();

  public MovieApi(Context c) {
    if (queue == null) queue = Volley.newRequestQueue(c.getApplicationContext());
  }

  public void cancel() {
    queue.cancelAll(tag);
  }

  public interface Result<T> {
    void success(T value);

    void error(String message);
  }

  public void popular(String type, Result<List<MediaItem>> cb) {
    list(type, null, cb);
  }

  public void search(String type, String query, Result<List<MediaItem>> cb) {
    if (query == null || query.trim().isEmpty()) {
      cb.error("Saisis un titre.");
      return;
    }
    list(type, query.trim(), cb);
  }

  private void list(String type, String query, Result<List<MediaItem>> cb) {
    List<MediaItem> items = new ArrayList<>();
    if (DEMO) {
      for (MediaItem m : Demo.items)
        if (m.type.equals(type)
            && (query == null
                || m.title.toLowerCase(Locale.FRANCE).contains(query.toLowerCase(Locale.FRANCE))))
          items.add(m);
      cb.success(items);
      return;
    }
    String path =
        query == null ? type + "/popular" : "search/" + type + "?query=" + Uri.encode(query);
    get(
        path,
        o -> {
          JSONArray a = o.getJSONArray("results");
          for (int i = 0; i < a.length(); i++) items.add(MediaItem.parse(a.getJSONObject(i), type));
          return items;
        },
        cb);
  }

  public void details(String type, int id, Result<MediaItem> cb) {
    if (DEMO) {
      for (MediaItem m : Demo.items)
        if (m.id == id && m.type.equals(type)) {
          cb.success(m);
          return;
        }
      cb.error("Titre absent de la démo.");
      return;
    }
    get(type + "/" + id, o -> MediaItem.parse(o, type), cb);
  }

  private interface Parser<T> {
    T read(JSONObject o) throws JSONException;
  }

  private <T> void get(String path, Parser<T> parser, Result<T> cb) {
    String url =
        "https://api.themoviedb.org/3/"
            + path
            + (path.contains("?") ? "&" : "?")
            + "language=fr-FR&api_key="
            + Uri.encode(BuildConfig.TMDB_API_KEY);
    JsonObjectRequest request =
        new JsonObjectRequest(
            Request.Method.GET,
            url,
            null,
            o -> {
              try {
                cb.success(parser.read(o));
              } catch (JSONException e) {
                cb.error("Réponse TMDB incomplète.");
              }
            },
            e ->
                cb.error(
                    e.networkResponse != null && e.networkResponse.statusCode == 401
                        ? "Clé TMDB v3 refusée. Vérifie local.properties."
                        : "Chargement impossible. Vérifie ta connexion et réessaie."));
    request.setTag(tag).setShouldCache(false);
    queue.add(request);
  }

  public void backdrop(ImageView view, MediaItem m) {
    if (m.backdrop.isEmpty()) {
      poster(view, m);
      return;
    }
    view.setTag(m.key());
    view.setImageResource(R.drawable.night);
    ImageRequest request = new ImageRequest(
        "https://image.tmdb.org/t/p/w780" + m.backdrop,
        bitmap -> { if (m.key().equals(view.getTag())) view.setImageBitmap(bitmap); },
        780, 0, ImageView.ScaleType.CENTER_CROP, Bitmap.Config.RGB_565,
        error -> { if (m.key().equals(view.getTag())) poster(view, m); });
    request.setTag(tag);
    queue.add(request);
  }

  public void poster(ImageView view, MediaItem m) {
    view.setTag(m.key());
    view.setImageResource(m.id % 2 == 0 ? R.drawable.dawn : R.drawable.night);
    if (m.poster.isEmpty()) return;
    ImageRequest r =
        new ImageRequest(
            "https://image.tmdb.org/t/p/w342" + m.poster,
            b -> {
              if (m.key().equals(view.getTag())) view.setImageBitmap(b);
            },
            342,
            513,
            ImageView.ScaleType.CENTER_CROP,
            Bitmap.Config.RGB_565,
            e -> {});
    r.setTag(tag);
    queue.add(r);
  }
}
