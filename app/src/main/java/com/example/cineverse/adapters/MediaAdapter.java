package com.example.cineverse.adapters;

import com.example.cineverse.R;
import com.example.cineverse.models.MediaItem;
import com.example.cineverse.network.MovieApi;
import android.content.Context;
import android.view.*;
import android.widget.*;
import java.util.List;

public class MediaAdapter extends ArrayAdapter<MediaItem> {
  private final MovieApi api;

  public MediaAdapter(Context c, List<MediaItem> data, MovieApi api) {
    super(c, R.layout.item_media, R.id.title, data);
    this.api = api;
  }

  @Override
  public View getView(int position, View row, ViewGroup parent) {
    // Adaptateurs, page 33 : réutiliser la ligne via ArrayAdapter.
    row = super.getView(position, row, parent);
    MediaItem m = getItem(position);

    ((TextView) row.findViewById(R.id.score)).setText(m.score());
    api.poster(row.findViewById(R.id.poster), m);
    return row;
  }
}
