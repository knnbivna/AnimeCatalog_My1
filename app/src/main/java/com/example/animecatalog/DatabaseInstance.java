package com.example.animecatalog;

import android.content.Context;
import androidx.room.Room;

public class DatabaseInstance {
    private static AppDatabase instance;

    public static synchronized AppDatabase get(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "anime-db"
                    )
                    .allowMainThreadQueries()
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}