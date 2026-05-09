package com.example.a71lostandfoundapp;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class AdvertListActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AdvertRepository.initialize(getApplicationContext());
        setContentView(R.layout.activity_advert_list);

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.listFragmentContainer, new AdvertListFragment())
                    .commit();
        }
    }
}

