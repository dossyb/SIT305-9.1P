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
    private final Double latitude;
    private final Double longitude;
    private final String placeId;

    @NonNull
    @ColumnInfo(defaultValue = "'Other'")
    private final String category;

    @NonNull
    @ColumnInfo(defaultValue = "''")
    private final String imageUri;

    public Advert(
            long id,
            String type,
            String name,
            String phone,
            String description,
            String dateTime,
            String location,
            Double latitude,
            Double longitude,
            String placeId,
            @NonNull String category,
            @NonNull String imageUri
    ) {
        this.id = id;
        this.type = type;
        this.name = name;
        this.phone = phone;
        this.description = description;
        this.dateTime = dateTime;
        this.location = location;
        this.latitude = latitude;
        this.longitude = longitude;
        this.placeId = placeId;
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

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public String getPlaceId() {
        return placeId;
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


