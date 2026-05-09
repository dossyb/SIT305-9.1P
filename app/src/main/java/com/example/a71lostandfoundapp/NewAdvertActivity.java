package com.example.a71lostandfoundapp;

import android.content.Intent;
import android.net.Uri;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.datepicker.MaterialDatePicker;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class NewAdvertActivity extends AppCompatActivity {

    private final Calendar selectedDateTime = Calendar.getInstance();
    private final ActivityResultLauncher<String[]> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(),
            this::onImageSelected
    );

    private EditText dateTimeEditText;
    private Uri selectedImageUri;
    private ImageView imagePreview;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_advert);

        RadioGroup typeGroup = findViewById(R.id.postTypeRadioGroup);
        EditText nameEditText = findViewById(R.id.nameEditText);
        EditText phoneEditText = findViewById(R.id.phoneEditText);
        EditText descriptionEditText = findViewById(R.id.descriptionEditText);
        dateTimeEditText = findViewById(R.id.dateTimeEditText);
        EditText locationEditText = findViewById(R.id.locationEditText);
        Spinner categorySpinner = findViewById(R.id.categorySpinner);
        Button selectImageButton = findViewById(R.id.selectImageButton);
        imagePreview = findViewById(R.id.imagePreview);
        Button saveButton = findViewById(R.id.saveAdvertButton);

        ArrayAdapter<CharSequence> categoryAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.advert_categories,
                android.R.layout.simple_spinner_item
        );
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(categoryAdapter);

        dateTimeEditText.setOnClickListener(v -> showDatePicker());
        dateTimeEditText.setFocusable(false);
        dateTimeEditText.setCursorVisible(false);
        selectImageButton.setOnClickListener(v -> imagePickerLauncher.launch(new String[]{"image/*"}));

        saveButton.setOnClickListener(v -> {
            RadioButton selectedTypeButton = findViewById(typeGroup.getCheckedRadioButtonId());
            String type = selectedTypeButton != null ? selectedTypeButton.getText().toString() : "";
            String name = nameEditText.getText().toString().trim();
            String phone = phoneEditText.getText().toString().trim();
            String description = descriptionEditText.getText().toString().trim();
            String dateTime = dateTimeEditText.getText().toString().trim();
            String location = locationEditText.getText().toString().trim();
            String category = categorySpinner.getSelectedItem() != null ? categorySpinner.getSelectedItem().toString() : "";

            if (TextUtils.isEmpty(type)) {
                Toast.makeText(this, R.string.select_post_type, Toast.LENGTH_SHORT).show();
                return;
            }
            if (TextUtils.isEmpty(name)) {
                nameEditText.setError(getString(R.string.required_field));
                return;
            }
            if (TextUtils.isEmpty(phone)) {
                phoneEditText.setError(getString(R.string.required_field));
                return;
            }
            if (TextUtils.isEmpty(description)) {
                descriptionEditText.setError(getString(R.string.required_field));
                return;
            }
            if (TextUtils.isEmpty(dateTime)) {
                Toast.makeText(this, R.string.select_date_time, Toast.LENGTH_SHORT).show();
                return;
            }
            if (TextUtils.isEmpty(location)) {
                locationEditText.setError(getString(R.string.required_field));
                return;
            }
            if (TextUtils.isEmpty(category)) {
                Toast.makeText(this, R.string.select_category, Toast.LENGTH_SHORT).show();
                return;
            }
            if (selectedImageUri == null) {
                Toast.makeText(this, R.string.select_image_required, Toast.LENGTH_SHORT).show();
                return;
            }

            AdvertRepository.addAdvert(type, name, phone, description, dateTime, location, category, selectedImageUri.toString());
            Toast.makeText(this, R.string.advert_saved, Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void onImageSelected(Uri uri) {
        if (uri == null) {
            return;
        }

        try {
            getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (SecurityException ignored) {
        }
        selectedImageUri = uri;
        imagePreview.setImageURI(uri);
    }

    private void showDatePicker() {
        MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.select_date)
                .build();
        datePicker.addOnPositiveButtonClickListener(selection -> {
            if (selection == null) {
                return;
            }
            Calendar date = Calendar.getInstance();
            date.setTimeInMillis(selection);
            selectedDateTime.set(Calendar.YEAR, date.get(Calendar.YEAR));
            selectedDateTime.set(Calendar.MONTH, date.get(Calendar.MONTH));
            selectedDateTime.set(Calendar.DAY_OF_MONTH, date.get(Calendar.DAY_OF_MONTH));
            showTimePicker();
        });
        datePicker.show(getSupportFragmentManager(), "datePicker");
    }

    private void showTimePicker() {
        int hour = selectedDateTime.get(Calendar.HOUR_OF_DAY);
        int minute = selectedDateTime.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this, (view, hourOfDay, minuteOfHour) -> {
            selectedDateTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
            selectedDateTime.set(Calendar.MINUTE, minuteOfHour);
            selectedDateTime.set(Calendar.SECOND, 0);
            selectedDateTime.set(Calendar.MILLISECOND, 0);
            dateTimeEditText.setText(formatDateTime(selectedDateTime.getTime()));
        }, hour, minute, false);
        timePickerDialog.show();
    }

    private String formatDateTime(Date date) {
        return new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(date);
    }
}


