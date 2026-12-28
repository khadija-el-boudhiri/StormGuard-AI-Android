package com.example.cineverse.models;

import androidx.annotation.NonNull;
import androidx.room.Entity;

// Comme Etudiant.java dans le TP : une classe représente une ligne de table.
@Entity(tableName = "favorites", primaryKeys = {"type", "id"})
public class Favorite {
    @NonNull public String type = "";
    public int id;
    public String title;
    public String poster;
}
