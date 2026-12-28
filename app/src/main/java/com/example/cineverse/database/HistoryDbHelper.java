package com.example.cineverse.database;

import com.example.cineverse.models.PreferencesData;
import com.example.cineverse.network.MovieApi;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class HistoryDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = MovieApi.DEMO ? "demo_history.db" : "history.db";
    private static final int DB_VERSION = 2;

    public HistoryDbHelper(Context context) {
        super(context.getApplicationContext(), DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        createHistory(db);
        db.execSQL("CREATE TABLE preferences (" +
                "id INTEGER PRIMARY KEY, " +
                "content_type TEXT NOT NULL, " +
                "genres TEXT NOT NULL)");

        // Une seule ligne : valeurs par défaut.
        db.execSQL("INSERT INTO preferences VALUES (1, 'all', '')");
    }

    private void createHistory(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE history (" +
                "_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "type TEXT NOT NULL, " +
                "media_id INTEGER NOT NULL, " +
                "title TEXT NOT NULL, " +
                "poster TEXT, " +
                "last_visit INTEGER NOT NULL, " +
                "UNIQUE(type, media_id))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // P3 v1 utilise déjà media_id et last_visit. P1 v1 utilise id et visited.
        boolean legacy;
        try (Cursor columns = db.rawQuery("SELECT * FROM history LIMIT 0", null)) {
            legacy = columns.getColumnIndex("visited") >= 0;
        }
        if (legacy) {
            db.execSQL("ALTER TABLE history RENAME TO history_v1");
            createHistory(db);
            db.execSQL("INSERT INTO history (_id,type,media_id,title,poster,last_visit) " +
                    "SELECT _id,type,id,title,poster,visited FROM history_v1");
            db.execSQL("DROP TABLE history_v1");
        }
    }

    public void recordVisit(String type, int id, String title, String poster) {
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("type", type);
        values.put("media_id", id);
        values.put("title", title);
        values.put("poster", poster);
        values.put("last_visit", System.currentTimeMillis());

        // Modifier la ligne existante, sinon insérer une nouvelle ligne.
        int nb = db.update("history", values, "type = ? AND media_id = ?",
                new String[]{type, String.valueOf(id)});
        if (nb == 0) {
            if (db.insert("history", null, values) == -1) {
                throw new IllegalStateException("Insertion historique impossible");
            }
        }
    }

    // Les fiches les plus récemment consultées apparaissent en premier.
    public Cursor queryAll() {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery("SELECT *, " +
                "CASE WHEN type = 'movie' THEN 'Film' ELSE 'Série' END AS type_label, " +
                "datetime(last_visit / 1000, 'unixepoch', 'localtime') AS visit_date " +
                "FROM history ORDER BY last_visit DESC, _id DESC", null);
    }

    public int deleteVisit(String type, int id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete("history", "type = ? AND media_id = ?",
                new String[]{type, String.valueOf(id)});
    }

    public PreferencesData getPreferences() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT content_type, genres FROM preferences WHERE id = 1", null);
        PreferencesData data = new PreferencesData("all", "");
        if (c.moveToFirst()) {
            data.contentType = c.getString(c.getColumnIndexOrThrow("content_type"));
            data.genres = c.getString(c.getColumnIndexOrThrow("genres"));
            // Lire les anciens choix P1 sans modifier les préférences stockées.
            if (data.genres.matches("[012](,[012])*")) {
                data.genres = data.genres.replace("0", "Action")
                        .replace("1", "Comédie").replace("2", "Drame");
            }
        }
        c.close();
        return data;
    }

    public void savePreferences(String type, String genres) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("content_type", type);
        values.put("genres", genres);

        int nb = db.update("preferences", values, "id = ?", new String[]{"1"});
        if (nb == 0) {
            values.put("id", 1);
            if (db.insert("preferences", null, values) == -1) {
                throw new IllegalStateException("Enregistrement impossible");
            }
        }
    }

    public void resetPreferences() {
        savePreferences("all", "");
    }
}
