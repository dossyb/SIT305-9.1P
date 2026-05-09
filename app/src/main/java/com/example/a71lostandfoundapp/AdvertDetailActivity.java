package com.example.a71lostandfoundapp;

import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class AdvertDetailActivity extends AppCompatActivity {

    public static final String EXTRA_ADVERT_ID = "extra_advert_id";

    private long advertId = -1L;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_advert_detail);

        TextView typeTextView = findViewById(R.id.detailTypeTextView);
        TextView categoryTextView = findViewById(R.id.detailCategoryTextView);
        TextView nameTextView = findViewById(R.id.detailNameTextView);
        TextView dateTextView = findViewById(R.id.detailDateTextView);
        TextView locationTextView = findViewById(R.id.detailLocationTextView);
        TextView descriptionTextView = findViewById(R.id.detailDescriptionTextView);
        TextView phoneTextView = findViewById(R.id.detailPhoneTextView);
        ImageView detailImageView = findViewById(R.id.detailImageView);
        Button removeButton = findViewById(R.id.removeAdvertButton);

        advertId = getIntent().getLongExtra(EXTRA_ADVERT_ID, -1L);
        Advert advert = AdvertRepository.getAdvert(advertId);

        if (advert == null) {
            Toast.makeText(this, R.string.advert_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setTitle(advert.getName());
        typeTextView.setText(advert.getType());
        categoryTextView.setText(getString(R.string.category_prefix, advert.getCategory()));
        nameTextView.setText(advert.getName());
        dateTextView.setText(advert.getDateTime());
        locationTextView.setText(advert.getLocation());
        descriptionTextView.setText(advert.getDescription());
        phoneTextView.setText(advert.getPhone());
        if (!advert.getImageUri().isEmpty()) {
            detailImageView.setImageURI(Uri.parse(advert.getImageUri()));
        }

        removeButton.setOnClickListener(v -> {
            AdvertRepository.removeAdvert(advertId);
            Toast.makeText(this, R.string.advert_removed, Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}

