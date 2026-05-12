package com.example.a71lostandfoundapp;

import android.Manifest;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.net.Uri;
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
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.widget.Autocomplete;
import com.google.android.libraries.places.widget.AutocompleteActivity;
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode;
import com.google.android.material.datepicker.MaterialDatePicker;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NewAdvertActivity extends AppCompatActivity {

    private final Calendar selectedDateTime = Calendar.getInstance();
    private final ActivityResultLauncher<String[]> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(),
            this::onImageSelected
    );
    private final ActivityResultLauncher<Intent> addressPickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Place place = Autocomplete.getPlaceFromIntent(result.getData());
                    onPlaceSelected(place);
                    return;
                }
                if (result.getResultCode() == AutocompleteActivity.RESULT_ERROR && result.getData() != null) {
                    Toast.makeText(this, R.string.location_picker_failed, Toast.LENGTH_SHORT).show();
                }
            }
    );
    private final ActivityResultLauncher<String[]> locationPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(),
            result -> {
                boolean granted = Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_COARSE_LOCATION))
                        || Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_FINE_LOCATION));
                if (granted) {
                    populateWithCurrentLocation();
                } else {
                    Toast.makeText(this, R.string.location_permission_denied, Toast.LENGTH_SHORT).show();
                }
            }
    );

    private EditText dateTimeEditText;
    private EditText locationEditText;
    private Uri selectedImageUri;
    private ImageView imagePreview;
    private FusedLocationProviderClient fusedLocationProviderClient;
    private Double selectedLatitude;
    private Double selectedLongitude;
    private String selectedPlaceId;
    private boolean isPlacesReady;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_advert);

        initializePlaces();
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);

        RadioGroup typeGroup = findViewById(R.id.postTypeRadioGroup);
        EditText nameEditText = findViewById(R.id.nameEditText);
        EditText phoneEditText = findViewById(R.id.phoneEditText);
        EditText descriptionEditText = findViewById(R.id.descriptionEditText);
        dateTimeEditText = findViewById(R.id.dateTimeEditText);
        locationEditText = findViewById(R.id.locationEditText);
        Spinner categorySpinner = findViewById(R.id.categorySpinner);
        Button selectImageButton = findViewById(R.id.selectImageButton);
        Button currentLocationButton = findViewById(R.id.currentLocationButton);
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
        locationEditText.setOnClickListener(v -> launchAddressPicker());
        locationEditText.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                v.clearFocus();
                launchAddressPicker();
            }
        });
        currentLocationButton.setOnClickListener(v -> requestCurrentLocation());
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

            AdvertRepository.addAdvert(
                    type,
                    name,
                    phone,
                    description,
                    dateTime,
                    location,
                    selectedLatitude,
                    selectedLongitude,
                    selectedPlaceId,
                    category,
                    selectedImageUri.toString()
            );
            Toast.makeText(this, R.string.advert_saved, Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void initializePlaces() {
        if (Places.isInitialized()) {
            isPlacesReady = true;
            return;
        }
        if (TextUtils.isEmpty(BuildConfig.MAPS_API_KEY)) {
            isPlacesReady = false;
            return;
        }
        if (!Places.isInitialized()) {
            Places.initialize(getApplicationContext(), BuildConfig.MAPS_API_KEY);
        }
        isPlacesReady = true;
    }

    private void launchAddressPicker() {
        if (!isPlacesReady) {
            Toast.makeText(this, R.string.maps_key_missing, Toast.LENGTH_SHORT).show();
            return;
        }
        List<Place.Field> fields = Arrays.asList(Place.Field.ID, Place.Field.ADDRESS, Place.Field.NAME, Place.Field.LAT_LNG);
        Intent intent = new Autocomplete.IntentBuilder(AutocompleteActivityMode.OVERLAY, fields).build(this);
        addressPickerLauncher.launch(intent);
    }

    private void onPlaceSelected(Place place) {
        String address = place.getAddress();
        String displayText = !TextUtils.isEmpty(address) ? address : place.getName();
        if (TextUtils.isEmpty(displayText)) {
            Toast.makeText(this, R.string.location_picker_failed, Toast.LENGTH_SHORT).show();
            return;
        }

        locationEditText.setText(displayText);
        selectedPlaceId = place.getId();
        if (place.getLatLng() != null) {
            selectedLatitude = place.getLatLng().latitude;
            selectedLongitude = place.getLatLng().longitude;
        }
    }

    private void requestCurrentLocation() {
        if (hasLocationPermission()) {
            populateWithCurrentLocation();
            return;
        }

        locationPermissionLauncher.launch(new String[]{
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION
        });
    }

    private boolean hasLocationPermission() {
        return ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private void populateWithCurrentLocation() {
        if (!hasLocationPermission()) {
            return;
        }

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedLocationProviderClient
                .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
                .addOnSuccessListener(this::handleLocationResult)
                .addOnFailureListener(exception -> Toast.makeText(this, R.string.current_location_failed, Toast.LENGTH_SHORT).show());
    }

    private void handleLocationResult(Location location) {
        if (location == null) {
            Toast.makeText(this, R.string.current_location_failed, Toast.LENGTH_SHORT).show();
            return;
        }

        selectedLatitude = location.getLatitude();
        selectedLongitude = location.getLongitude();
        selectedPlaceId = null;
        String reverseGeocodedAddress = reverseGeocode(selectedLatitude, selectedLongitude);
        if (TextUtils.isEmpty(reverseGeocodedAddress)) {
            reverseGeocodedAddress = getString(R.string.lat_lng_fallback, selectedLatitude, selectedLongitude);
        }
        locationEditText.setText(reverseGeocodedAddress);
    }

    private String reverseGeocode(double latitude, double longitude) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> results = geocoder.getFromLocation(latitude, longitude, 1);
            if (results == null || results.isEmpty()) {
                return "";
            }
            Address address = results.get(0);
            return address.getAddressLine(0) != null ? address.getAddressLine(0) : "";
        } catch (IOException ignored) {
            return "";
        }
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


