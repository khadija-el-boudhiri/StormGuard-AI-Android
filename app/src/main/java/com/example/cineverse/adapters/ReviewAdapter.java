package com.example.cineverse.adapters;

import com.example.cineverse.R;
import com.example.cineverse.activities.LibraryMedia;
import com.example.cineverse.models.Review;
import com.example.cineverse.network.MovieApi;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import java.text.DateFormat;
import java.util.Date;
import java.util.List;

public class ReviewAdapter extends ArrayAdapter<Review> {
    public interface Listener {
        void onEdit(Review review);
        void onDelete(Review review);
    }

    private final MovieApi api;
    private final Listener listener;

    public ReviewAdapter(Context context, List<Review> items, MovieApi api, Listener listener) {
        super(context, R.layout.item_review, items);
        this.api = api;
        this.listener = listener;
    }

    @Override
    public View getView(int position, View row, ViewGroup parent) {
        if (row == null) {
            row = LayoutInflater.from(getContext()).inflate(R.layout.item_review, parent, false);
        }
        Review item = getItem(position);
        if (item != null) {
            TextView title = row.findViewById(R.id.p2ReviewTitle);
            TextView rating = row.findViewById(R.id.p2ReviewRating);
            TextView comment = row.findViewById(R.id.p2ReviewComment);
            TextView date = row.findViewById(R.id.p2ReviewDate);
            ImageView poster = row.findViewById(R.id.p2ReviewPoster);
            Button edit = row.findViewById(R.id.p2ReviewEdit);
            Button delete = row.findViewById(R.id.p2ReviewDelete);
            title.setText(LibraryMedia.text(item.title));
            rating.setText(LibraryMedia.label(item.type) + "  •  ★ " + item.rating + "/5");
            String note = LibraryMedia.text(item.comment);
            comment.setText(note);
            comment.setVisibility(note.isEmpty() ? View.GONE : View.VISIBLE);
            date.setText(item.updatedAt > 0
                    ? DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                        .format(new Date(item.updatedAt))
                    : "Date non enregistrée");
            LibraryMedia.poster(api, poster, item.type, item.id, item.title, item.poster);
            edit.setOnClickListener(v -> listener.onEdit(item));
            delete.setOnClickListener(v -> listener.onDelete(item));
        }
        return row;
    }
}
