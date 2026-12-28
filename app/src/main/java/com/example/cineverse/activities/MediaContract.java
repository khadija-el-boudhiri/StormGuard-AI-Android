package com.example.cineverse.activities;

import com.example.cineverse.models.MediaItem;
import android.content.*;

public final class MediaContract {
  public static final String ID = "media_id", TYPE = "media_type";
  public static final String MOVIE = "movie", TV = "tv";

  public static Intent details(Context context, MediaItem m) {
    return new Intent(context, DetailActivity.class).putExtra(ID, m.id).putExtra(TYPE, m.type);
  }
}
