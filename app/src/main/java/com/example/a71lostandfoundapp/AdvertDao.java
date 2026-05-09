package com.example.a71lostandfoundapp;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface AdvertDao {

    @Insert
    long insert(Advert advert);

    @Query("SELECT * FROM adverts ORDER BY id DESC")
    List<Advert> getAllAdvertsReversed();

    @Query("SELECT * FROM adverts WHERE category = :category ORDER BY id DESC")
    List<Advert> getAdvertsByCategory(String category);

    @Query("SELECT * FROM adverts WHERE id = :id LIMIT 1")
    Advert getAdvert(long id);

    @Query("DELETE FROM adverts WHERE id = :id")
    void deleteAdvertById(long id);
}

