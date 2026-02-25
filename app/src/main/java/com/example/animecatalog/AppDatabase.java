package com.example.animecatalog;

import androidx.room.Database;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters; // Нужно добавить этот импорт

import com.example.animecatalog.model.FavoriteAnime;
import com.example.animecatalog.db.WatchedAnime;
import com.example.animecatalog.db.WatchedAnimeDao;
import com.example.animecatalog.network.Converters; // Импорт твоего класса с конвертерами

// Указываем Room использовать наш класс Converters
@Database(entities = {FavoriteAnime.class, WatchedAnime.class}, version = 2)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {
    public abstract AnimeDao animeDao();
    public abstract WatchedAnimeDao watchedAnimeDao();
}