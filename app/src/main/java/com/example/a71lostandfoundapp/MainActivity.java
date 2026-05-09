package com.example.a71lostandfoundapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button newAdvertButton = findViewById(R.id.newAdvertButton);
        Button showAllButton = findViewById(R.id.showAllButton);

        newAdvertButton.setOnClickListener(v -> startActivity(new Intent(this, NewAdvertActivity.class)));
        showAllButton.setOnClickListener(v -> startActivity(new Intent(this, AdvertListActivity.class)));
    }
}