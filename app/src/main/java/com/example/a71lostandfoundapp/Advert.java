package com.example.a71lostandfoundapp;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "adverts")
public class Advert {
    public static final String TYPE_LOST = "Lost";
    public static final String TYPE_FOUND = "Found";

    @PrimaryKey(autoGenerate = true)
    private final long id;
    private final String type;
    private final String name;
    private final String phone;
    private final String description;
    private final String dateTime;
    private final String location;

    @NonNull
    @ColumnInfo(defaultValue = "'Other'")
    private final String category;

    @NonNull
    @ColumnInfo(defaultValue = "''")
    private final String imageUri;

    public Advert(long id, String type, String name, String phone, String description, String dateTime, String location, @NonNull String category, @NonNull String imageUri) {
        this.id = id;
        this.type = type;
        this.name = name;
        this.phone = phone;
        this.description = description;
        this.dateTime = dateTime;
        this.location = location;
        this.category = category;
        this.imageUri = imageUri;
    }

    public long getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getDescription() {
        return description;
    }

    public String getDateTime() {
        return dateTime;
    }

    public String getLocation() {
        return location;
    }

    @NonNull
    public String getCategory() {
        return category;
    }

    @NonNull
    public String getImageUri() {
        return imageUri;
    }
}


