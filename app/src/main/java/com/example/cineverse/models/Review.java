package com.example.cineverse.models;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;

@Entity(tableName = "reviews", primaryKeys = {"type", "id"})
public class Review {
    @NonNull public String type = "";
    public int id;
    public String title;
    public String poster;
    public int rating;
    public String comment;
    @ColumnInfo(name = "updated_at", defaultValue = "0")
    public long updatedAt;
}
