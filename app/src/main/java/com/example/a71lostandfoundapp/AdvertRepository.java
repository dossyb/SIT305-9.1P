package com.example.a71lostandfoundapp;

import android.content.Context;

import java.util.List;

public final class AdvertRepository {
    private static AdvertDao advertDao;

    private AdvertRepository() {
    }

    public static synchronized void initialize(Context context) {
        if (advertDao == null) {
            advertDao = AdvertDatabase.getInstance(context).advertDao();
        }
    }

    private static AdvertDao getAdvertDao() {
        if (advertDao == null) {
            throw new IllegalStateException("AdvertRepository has not been initialized");
        }
        return advertDao;
    }

    public static synchronized void addAdvert(
            String type,
            String name,
            String phone,
            String description,
            String dateTime,
            String location,
            Double latitude,
            Double longitude,
            String placeId,
            String category,
            String imageUri
    ) {
        getAdvertDao().insert(new Advert(
                0L,
                type,
                name,
                phone,
                description,
                dateTime,
                location,
                latitude,
                longitude,
                placeId,
                category,
                imageUri
        ));
    }

    public static synchronized List<Advert> getAllAdverts() {
        return getAdvertDao().getAllAdvertsReversed();
    }

    public static synchronized Advert getAdvert(long id) {
        return getAdvertDao().getAdvert(id);
    }

    public static synchronized void removeAdvert(long id) {
        getAdvertDao().deleteAdvertById(id);
    }

    public static synchronized List<Advert> getAllAdvertsReversed() {
        return getAdvertDao().getAllAdvertsReversed();
    }

    public static synchronized List<Advert> getAdvertsByCategory(String category) {
        return getAdvertDao().getAdvertsByCategory(category);
    }
}



