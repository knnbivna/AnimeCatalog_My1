package com.example.animecatalog.db;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface WatchedAnimeDao {

    // Вставляем новое просмотренное аниме. Если ID уже есть, игнорируем
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insert(com.example.animecatalog.db.WatchedAnime watchedAnime);

    // Удаляем аниме из просмотренного
    @Delete
    void delete(com.example.animecatalog.db.WatchedAnime watchedAnime);

    // Получаем аниме по ID (для проверки, уже просмотрено ли)
    @Query("SELECT * FROM watched_anime WHERE animeId = :id LIMIT 1")
    com.example.animecatalog.db.WatchedAnime getWatchedById(int id);

    // Получаем все просмотренные аниме
    @Query("SELECT * FROM watched_anime")
    List<com.example.animecatalog.db.WatchedAnime> getAllWatched();

    // Считаем количество просмотренных
    @Query("SELECT COUNT(*) FROM watched_anime")
    int getWatchedCount();
}