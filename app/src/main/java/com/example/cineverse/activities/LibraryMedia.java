package com.example.cineverse.activities;

import com.example.cineverse.models.MediaItem;
import com.example.cineverse.network.MovieApi;
import android.content.Context;
import android.content.Intent;
import android.widget.ImageView;

// Petit raccord : réutilise les identifiants et le chargeur d'affiches de P1.
public final class LibraryMedia {
    static final String TITLE = "title";
    static final String POSTER = "poster_path";

    private LibraryMedia() {}

    static boolean valid(String type, int id) {
        return id > 0 && (MediaContract.MOVIE.equals(type) || MediaContract.TV.equals(type));
    }

    public static String text(String value) {
        return value == null ? "" : value;
    }

    public static String label(String type) {
        return MediaContract.TV.equals(type) ? "Série" : "Film";
    }

    static Intent details(Context context, String type, int id) {
        return new Intent(context, DetailActivity.class)
                .putExtra(MediaContract.TYPE, type)
                .putExtra(MediaContract.ID, id);
    }

    static Intent rating(Context context, String type, int id, String title, String poster) {
        return new Intent(context, RatingActivity.class)
                .putExtra(MediaContract.ID, id)
                .putExtra(MediaContract.TYPE, type)
                .putExtra(TITLE, title)
                .putExtra(POSTER, poster);
    }

    public static void poster(MovieApi api, ImageView image, String type, int id,
                       String title, String poster) {
        // Pas de nouvelle requête de détails : uniquement l'affiche connue.
        MediaItem media = new MediaItem(id, type, text(title), text(poster),
                "", "", "", -1);
        api.poster(image, media);
    }
}
