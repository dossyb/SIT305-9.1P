package com.example.a71lostandfoundapp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CircleOptions;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class MapAdvertsActivity extends AppCompatActivity implements OnMapReadyCallback {

    private final ActivityResultLauncher<String[]> locationPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(),
            result -> {
                boolean granted = Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_COARSE_LOCATION))
                        || Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_FINE_LOCATION));
                if (granted) {
                    enableMyLocationLayer();
                    loadCurrentLocation();
                } else {
                    Toast.makeText(this, R.string.location_permission_denied, Toast.LENGTH_SHORT).show();
                    renderMapData();
                }
            }
    );

    private GoogleMap googleMap;
    private FusedLocationProviderClient fusedLocationProviderClient;
    private SeekBar radiusSeekBar;
    private TextView radiusValueTextView;
    private LatLng userLatLng;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map_adverts);

        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);
        radiusSeekBar = findViewById(R.id.radiusSeekBar);
        radiusValueTextView = findViewById(R.id.radiusValueTextView);

        radiusSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                updateRadiusLabel();
                renderMapData();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        updateRadiusLabel();

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapFragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;
        googleMap.getUiSettings().setZoomControlsEnabled(true);
        enableMyLocationLayer();
        loadCurrentLocation();
    }

    private void updateRadiusLabel() {
        radiusValueTextView.setText(getString(R.string.map_radius_value, getSelectedRadiusKm()));
    }

    private int getSelectedRadiusKm() {
        return radiusSeekBar.getProgress() + 1;
    }

    private boolean hasLocationPermission() {
        return ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED;
    }

    private void enableMyLocationLayer() {
        if (googleMap == null || hasLocationPermission()) {
            return;
        }
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        googleMap.setMyLocationEnabled(true);
    }

    private void loadCurrentLocation() {
        if (googleMap == null) {
            return;
        }
        if (hasLocationPermission()) {
            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
            });
            return;
        }

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedLocationProviderClient
                .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        userLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                    }
                    renderMapData();
                })
                .addOnFailureListener(exception -> {
                    Toast.makeText(this, R.string.current_location_failed, Toast.LENGTH_SHORT).show();
                    renderMapData();
                });
    }

    private void renderMapData() {
        if (googleMap == null) {
            return;
        }

        List<Advert> adverts = AdvertRepository.getAllAdvertsReversed();
        googleMap.clear();

        LatLngBounds.Builder boundsBuilder = new LatLngBounds.Builder();
        boolean hasAnyMarker = false;
        double radiusMeters = getSelectedRadiusKm() * 1000d;

        if (userLatLng != null) {
            googleMap.addMarker(new MarkerOptions()
                    .position(userLatLng)
                    .title(getString(R.string.map_you_are_here))
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));
            googleMap.addCircle(new CircleOptions()
                    .center(userLatLng)
                    .radius(radiusMeters)
                    .strokeWidth(3f)
                    .strokeColor(0xFF1E88E5)
                    .fillColor(0x332196F3));
            boundsBuilder.include(userLatLng);
            hasAnyMarker = true;
        }

        for (Advert advert : adverts) {
            LatLng advertLatLng = resolveAdvertLatLng(advert);
            if (advertLatLng == null) {
                continue;
            }

            if (userLatLng != null && !isWithinRadius(userLatLng, advertLatLng, radiusMeters)) {
                continue;
            }

            googleMap.addMarker(new MarkerOptions()
                    .position(advertLatLng)
                    .title(advert.getName())
                    .snippet(getString(R.string.type_with_date, advert.getType(), advert.getDateTime())));
            boundsBuilder.include(advertLatLng);
            hasAnyMarker = true;
        }

        if (!hasAnyMarker) {
            Toast.makeText(this, R.string.map_no_results_in_radius, Toast.LENGTH_SHORT).show();
            if (userLatLng != null) {
                googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, 11f));
            }
            return;
        }

        googleMap.animateCamera(CameraUpdateFactory.newLatLngBounds(boundsBuilder.build(), 120));
    }

    private boolean isWithinRadius(LatLng center, LatLng target, double radiusMeters) {
        float[] result = new float[1];
        Location.distanceBetween(center.latitude, center.longitude, target.latitude, target.longitude, result);
        return result[0] <= radiusMeters;
    }

    private LatLng resolveAdvertLatLng(Advert advert) {
        if (advert.getLatitude() != null && advert.getLongitude() != null) {
            return new LatLng(advert.getLatitude(), advert.getLongitude());
        }
        if (TextUtils.isEmpty(advert.getLocation())) {
            return null;
        }

        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocationName(advert.getLocation(), 1);
            if (addresses == null || addresses.isEmpty()) {
                return null;
            }
            Address first = addresses.get(0);
            return new LatLng(first.getLatitude(), first.getLongitude());
        } catch (IOException ignored) {
            return null;
        }
    }
}

