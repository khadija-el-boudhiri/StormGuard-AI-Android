package com.example.cineverse.database;

import com.example.cineverse.models.Review;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface ReviewDao {
    // Contrat existant de DetailActivity : 0 signifie non noté.
    @Query("SELECT COALESCE((SELECT rating FROM reviews WHERE type = :type AND id = :id), 0)")
    int read(String type, int id);

    @Insert
    long insert(Review item);

    @Update
    int update(Review item);

    @Delete
    int delete(Review item);

    @Query("SELECT * FROM reviews WHERE type = :type AND id = :id")
    Review getByKey(String type, int id);

    @Query("SELECT * FROM reviews ORDER BY updated_at DESC, type, id")
    List<Review> getAll();
}
