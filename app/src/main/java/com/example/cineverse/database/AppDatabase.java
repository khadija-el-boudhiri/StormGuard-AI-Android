package com.example.cineverse.database;

import com.example.cineverse.models.Favorite;
import com.example.cineverse.models.Review;
import com.example.cineverse.network.MovieApi;
import android.content.Context;
import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

// Même déclaration @Database que dans AppDataBase.java du TP.
@Database(entities = {Favorite.class, Review.class}, version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    public abstract FavoriteDao favoriteDao();
    public abstract ReviewDao reviewDao();

    private static AppDatabase instance;

    // P1 avait déjà une version 1 sans commentaire ni date.
    // On ajoute les deux colonnes sans supprimer les données existantes.
    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("ALTER TABLE reviews ADD COLUMN comment TEXT");
            db.execSQL("ALTER TABLE reviews ADD COLUMN updated_at INTEGER NOT NULL DEFAULT 0");
        }
    };

    // Une seule instance Room partagée par toutes les activités.
    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            String filename = MovieApi.DEMO ? "demo_library.db" : "library.db";
            instance = Room.databaseBuilder(context.getApplicationContext(),
                    AppDatabase.class, filename)
                    .addMigrations(MIGRATION_1_2)
                    .build();
        }
        return instance;
    }
}
