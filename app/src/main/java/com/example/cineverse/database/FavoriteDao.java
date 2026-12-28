package com.example.cineverse.database;

import com.example.cineverse.models.Favorite;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface FavoriteDao {
    // Contrat existant de DetailActivity / Team : 0 si absent, 1 si présent.
    @Query("SELECT COUNT(*) FROM favorites WHERE type = :type AND id = :id")
    int read(String type, int id);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insert(Favorite item);

    @Update
    int update(Favorite item);

    @Delete
    int delete(Favorite item);

    @Query("SELECT * FROM favorites ORDER BY title COLLATE NOCASE, type, id")
    List<Favorite> getAll();
}
