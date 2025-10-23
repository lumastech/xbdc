package com.edurole.ibuy;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationAvailability;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;

public class LocationHelper {
    private static final String PREF_NAME = "location_prefs";
    private static final String KEY_LAST_LATITUDE = "last_latitude";
    private static final String KEY_LAST_LONGITUDE = "last_longitude";
    private static final String KEY_LAST_LOCATION_TIME = "last_location_time";
    private static final long LOCATION_CACHE_DURATION = 2 * 60 * 1000; // 5 minutes
    private static final int LOCATION_REQUEST_TIMEOUT = 120000; // 30 seconds

    private FusedLocationProviderClient fusedLocationClient;
    private SharedPreferences locationPrefs;
    private Handler timeoutHandler;
    private ActivityResultLauncher<String[]> locationPermissionRequest;
    private Fragment fragment;
    private LocationCallback locationCallback;
    private Context context;

    public interface LocationListener {
        void onLocationReceived(Location location);
        void onLocationError(String message);
    }

    private LocationListener locationListener;

    public void initialize(Fragment fragment, LocationListener listener, Context context) {
        this.context = context;
        this.fragment = fragment;
        this.locationListener = listener;
        this.fusedLocationClient = LocationServices.getFusedLocationProviderClient(fragment.requireContext());
        this.locationPrefs = fragment.requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.timeoutHandler = new Handler();


        setupPermissionLauncher();
    }

    private void setupPermissionLauncher() {
        locationPermissionRequest = fragment.registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                result -> {
                    Boolean fineLocationGranted = result.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false);
                    Boolean coarseLocationGranted = result.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false);

                    if (fineLocationGranted != null && fineLocationGranted) {
                        onLocationPermissionGranted(true);
                    } else if (coarseLocationGranted != null && coarseLocationGranted) {
                        onLocationPermissionGranted(false);
                    } else {
                        onLocationPermissionDenied();
                    }
                });
    }

    private void onLocationPermissionGranted(boolean isFineLocation) {
        if (isLocationEnabled()) {
            requestFreshLocationWithTimeout();
        } else {
            promptEnableLocation();
        }
    }

    private void onLocationPermissionDenied() {
        if (locationListener != null) {
            locationListener.onLocationError("Location permission is required to get your coordinates.");
        }
    }

    public void getCoordinates() {
        try {
            // First, check if we have a valid cached location
            Location cachedLocation = getCachedLocation();
            if (cachedLocation != null) {
                if (locationListener != null) {
                    locationListener.onLocationReceived(cachedLocation);
                }
                showToast("Using cached location");
                return;
            }

            // Check location permissions
            if (!hasLocationPermissions()) {
                requestLocationPermissions();
                return;
            }

            // Check if location services are enabled
            if (!isLocationEnabled()) {
                promptEnableLocation();
                return;
            }

            // Use LocationRequest for more reliable results
            requestFreshLocationWithTimeout();

        } catch (Exception e) {
            if (locationListener != null) {
                locationListener.onLocationError("Unable to get location: " + e.getMessage());
            }
        }
    }

    // Location caching methods
    private Location getCachedLocation() {
        try {
            long lastLocationTime = locationPrefs.getLong(KEY_LAST_LOCATION_TIME, 0);
            long currentTime = System.currentTimeMillis();

            // Check if cached location is still valid
            if (currentTime - lastLocationTime < LOCATION_CACHE_DURATION) {
                double latitude = Double.longBitsToDouble(locationPrefs.getLong(KEY_LAST_LATITUDE, 0));
                double longitude = Double.longBitsToDouble(locationPrefs.getLong(KEY_LAST_LONGITUDE, 0));

                // Validate coordinates
                if (isValidCoordinate(latitude) && isValidCoordinate(longitude)) {
                    Location location = new Location("cached");
                    location.setLatitude(latitude);
                    location.setLongitude(longitude);
                    location.setTime(lastLocationTime);
                    return location;
                }
            }
        } catch (Exception e) {
            Log.e("LocationHelper", "Error reading cached location", e);
        }
        return null;
    }

    private void cacheLocation(Location location) {
        try {
            SharedPreferences.Editor editor = locationPrefs.edit();
            editor.putLong(KEY_LAST_LATITUDE, Double.doubleToRawLongBits(location.getLatitude()));
            editor.putLong(KEY_LAST_LONGITUDE, Double.doubleToRawLongBits(location.getLongitude()));
            editor.putLong(KEY_LAST_LOCATION_TIME, System.currentTimeMillis());
            editor.apply();
        } catch (Exception e) {
            Log.e("LocationHelper", "Error caching location", e);
        }
    }

    private boolean isValidCoordinate(double coordinate) {
        return coordinate != 0.0 && Math.abs(coordinate) <= 180.0;
    }

    // Enhanced location request with LocationRequest
    private void requestFreshLocationWithTimeout() {
        if (!hasLocationPermissions()) {
            return;
        }

        LocationRequest locationRequest = LocationRequest.create()
                .setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY)
                .setInterval(10000)
                .setFastestInterval(5000)
                .setMaxWaitTime(15000)
                .setNumUpdates(1);

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {
                removeTimeout();
                if (locationResult != null) {
                    Location location = locationResult.getLastLocation();
                    if (location != null && isValidCoordinate(location.getLatitude())
                            && isValidCoordinate(location.getLongitude())) {

                        cacheLocation(location);
                        if (locationListener != null) {
                            locationListener.onLocationReceived(location);
                        }
                        showToast("Location updated successfully");
                    } else {
                        tryLastKnownLocation();
                    }
                }
                fusedLocationClient.removeLocationUpdates(locationCallback);
            }

            @Override
            public void onLocationAvailability(LocationAvailability locationAvailability) {
                if (!locationAvailability.isLocationAvailable()) {
                    removeTimeout();
                    if (locationListener != null) {
                        locationListener.onLocationError("Location is temporarily unavailable. Please check your connection and try again.");
                    }
                    fusedLocationClient.removeLocationUpdates(locationCallback);
                }
            }
        };

        setupLocationTimeout();

        if (ActivityCompat.checkSelfPermission(fragment.requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, null);
        }
    }

    private void setupLocationTimeout() {
        timeoutHandler.postDelayed(() -> {
            showToast("Location request timed out. Using last known location if available.");
            if (locationCallback != null) {
                fusedLocationClient.removeLocationUpdates(locationCallback);
            }
            tryLastKnownLocation();
        }, LOCATION_REQUEST_TIMEOUT);
    }

    private void removeTimeout() {
        if (timeoutHandler != null) {
            timeoutHandler.removeCallbacksAndMessages(null);
        }
    }

    // Fallback to last known location
    private void tryLastKnownLocation() {
        if (!hasLocationPermissions()) {
            return;
        }

        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(fragment.requireActivity(), location -> {
                    if (location != null && isValidCoordinate(location.getLatitude())
                            && isValidCoordinate(location.getLongitude())) {

                        cacheLocation(location);
                        if (locationListener != null) {
                            locationListener.onLocationReceived(location);
                        }
                        showToast("Using last known location");
                    } else {
                        if (locationListener != null) {
                            locationListener.onLocationError("Unable to get current location. Please ensure location services are enabled and try again.");
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    if (locationListener != null) {
                        locationListener.onLocationError("Location error: " + e.getMessage());
                    }
                });
    }

    // Permission request method
    private void requestLocationPermissions() {
        if (locationPermissionRequest != null) {
            locationPermissionRequest.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        } else {
            if (locationListener != null) {
                locationListener.onLocationError("Location permission system not initialized");
            }
        }
    }

    // Helper methods
    private boolean hasLocationPermissions() {
        return ActivityCompat.checkSelfPermission(fragment.requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(fragment.requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION)
                        == PackageManager.PERMISSION_GRANTED;
    }

    private boolean isLocationEnabled() {
        LocationManager locationManager = (LocationManager) fragment.requireContext().getSystemService(Context.LOCATION_SERVICE);
        return locationManager != null &&
                (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                        locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER));
    }

    private void promptEnableLocation() {
        AlertDialog.Builder builder = new AlertDialog.Builder(fragment.requireContext());
        builder.setTitle("Location Required")
                .setMessage("Please turn on location services to get your current coordinates.")
                .setPositiveButton("Enable Location", (dialog, which) -> {
                    Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                    if (intent.resolveActivity(fragment.requireContext().getPackageManager()) != null) {
                        fragment.startActivity(intent);
                    }
                })
                .setNegativeButton("Cancel", (dialog, which) -> {
                    if (locationListener != null) {
                        locationListener.onLocationError("Location services are required.");
                    }
                })
                .show();
    }

    // Utility methods
    private void showToast(String message) {
        Toast.makeText(fragment.requireContext(), message, Toast.LENGTH_SHORT).show();
    }

    public void cleanup() {
        if (timeoutHandler != null) {
            timeoutHandler.removeCallbacksAndMessages(null);
        }
        if (locationCallback != null) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }
    }
}