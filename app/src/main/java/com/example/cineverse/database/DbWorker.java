package com.example.cineverse.database;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Exigence du guide : un seul thread secondaire partagé par le groupe.
public class DbWorker {
    public static final ExecutorService EXECUTOR =
            Executors.newSingleThreadExecutor();
}
