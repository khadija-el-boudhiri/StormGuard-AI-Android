package com.example.cineverse.adapters;

import com.example.cineverse.R;
import com.example.cineverse.activities.LibraryMedia;
import com.example.cineverse.models.Favorite;
import com.example.cineverse.network.MovieApi;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.List;

public class FavoriteAdapter extends ArrayAdapter<Favorite> {
    public interface Listener {
        void onRemove(Favorite favorite);
    }

    private final MovieApi api;
    private final Listener listener;

    public FavoriteAdapter(Context context, List<Favorite> items, MovieApi api, Listener listener) {
        super(context, R.layout.item_favorite, items);
        this.api = api;
        this.listener = listener;
    }

    @Override
    public View getView(int position, View row, ViewGroup parent) {
        if (row == null) {
            row = LayoutInflater.from(getContext()).inflate(R.layout.item_favorite, parent, false);
        }
        Favorite item = getItem(position);
        if (item != null) {
            TextView title = row.findViewById(R.id.p2FavoriteTitle);
            TextView type = row.findViewById(R.id.p2FavoriteType);
            ImageView poster = row.findViewById(R.id.p2FavoritePoster);
            Button remove = row.findViewById(R.id.p2FavoriteRemove);
            title.setText(LibraryMedia.text(item.title));
            type.setText(LibraryMedia.label(item.type));
            LibraryMedia.poster(api, poster, item.type, item.id, item.title, item.poster);
            remove.setOnClickListener(v -> listener.onRemove(item));
        }
        return row;
    }
}
