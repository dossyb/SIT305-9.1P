package com.example.a71lostandfoundapp;

import android.app.Application;

public class LostAndFoundApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        AdvertRepository.initialize(this);
    }
}

