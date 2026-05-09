package com.example.a71lostandfoundapp;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {Advert.class}, version = 4, exportSchema = false)
public abstract class AdvertDatabase extends RoomDatabase {

    private static volatile AdvertDatabase INSTANCE;

    public abstract AdvertDao advertDao();

    public static AdvertDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AdvertDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AdvertDatabase.class,
                                    "lost_and_found.db")
                            .allowMainThreadQueries()
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}

