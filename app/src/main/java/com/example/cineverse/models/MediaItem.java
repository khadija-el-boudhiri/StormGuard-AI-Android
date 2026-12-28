package com.example.cineverse.models;

import com.example.cineverse.network.MovieApi;
import java.util.*;
import org.json.*;

public final class MediaItem {
  public final int id;
  public final String type, title, poster, date, summary, duration;
  public String backdrop = "";
  public final double vote;
  public final Set<Integer> genres = new HashSet<>();

  public MediaItem(
      int id,
      String type,
      String title,
      String poster,
      String date,
      String summary,
      String duration,
      double vote,
      int... ids) {
    this.id = id;
    this.type = type;
    this.title = title;
    this.poster = poster;
    this.date = date;
    this.summary = summary;
    this.duration = duration;
    this.vote = vote;
    for (int n : ids) genres.add(n);
  }

  private static String field(JSONObject o, String k) {
    return o.isNull(k) ? "" : o.optString(k);
  }

  public static MediaItem parse(JSONObject o, String type) throws JSONException {
    boolean tv = type.equals("tv");
    int length = o.optInt(tv ? "number_of_seasons" : "runtime");
    String info =
        length <= 0 ? "" : length + (tv ? (length == 1 ? " saison" : " saisons") : " min");
    MediaItem m =
        new MediaItem(
            o.getInt("id"),
            type,
            field(o, tv ? "name" : "title"),
            field(o, "poster_path"),
            field(o, tv ? "first_air_date" : "release_date"),
            field(o, "overview"),
            info,
            o.optInt("vote_count") > 0 ? o.optDouble("vote_average", -1) : -1);
    m.backdrop = field(o, "backdrop_path");
    JSONArray a = o.optJSONArray("genre_ids");
    if (a != null) for (int i = 0; i < a.length(); i++) m.genres.add(a.getInt(i));
    a = o.optJSONArray("genres");
    if (a != null)
      for (int i = 0; i < a.length(); i++) m.genres.add(a.getJSONObject(i).getInt("id"));
    return m;
  }

  @Override
  public String toString() {
    return heading();
  }

  public String key() {
    return type + "_" + id;
  }

  public String label() {
    return type.equals("tv") ? "Série" : "Film";
  }

  public String heading() {
    return title + (date.length() >= 4 ? " (" + date.substring(0, 4) + ")" : "");
  }

  public String score() {
    return label()
        + (vote < 0
            ? ""
            : String.format(
                Locale.FRANCE, "   •   ★ %s %.1f/10", MovieApi.DEMO ? "Démo" : "TMDB", vote));
  }
}
