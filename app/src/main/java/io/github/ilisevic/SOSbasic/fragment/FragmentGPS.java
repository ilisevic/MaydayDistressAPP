package io.github.ilisevic.SOSbasic.fragment;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import java.util.Locale;

import io.github.ilisevic.SOSbasic.R;

public class FragmentGPS extends Fragment {

    private static final String TAG = "SOS_GPS";
    private static final int LOCATION_PERMISSION = 10;

    private Button btnGetGps;
    private Button btnSend;
    private TextView tv;

    private LocationManager locationManager;
    private Location bestLocation;

    private static final long MAX_AGE_MS = 60000;

    private final LocationListener locationListener =
            new LocationListener() {

                @Override
                public void onLocationChanged(Location location) {

                    Log.i(TAG, "Location received: "
                            + location.getProvider()
                            + ", accuracy: "
                            + location.getAccuracy());

                    updateLocation(location);
                }

                @Override
                public void onProviderEnabled(String provider) {
                    Log.i(TAG, "Provider enabled: " + provider);
                }

                @Override
                public void onProviderDisabled(String provider) {
                    Log.i(TAG, "Provider disabled: " + provider);
                }

                @Override
                public void onStatusChanged(
                        String provider, int status, Bundle extras) {
                }
            };

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_gps, container, false);

        btnGetGps = view.findViewById(R.id.btnGetGps);
        btnSend = view.findViewById(R.id.btnSend);
        tv = view.findViewById(R.id.textView);

        locationManager = (LocationManager)
                requireContext().getSystemService(
                        Context.LOCATION_SERVICE);

        btnGetGps.setOnClickListener(v -> startLocation());
        btnSend.setOnClickListener(v -> shareLocation());

        return view;
    }

    private boolean hasFinePermission() {
        return ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;
    }

    private boolean hasCoarsePermission() {
        return ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;
    }

    private void startLocation() {

        if (!hasFinePermission() && !hasCoarsePermission()) {

            requestPermissions(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            }, LOCATION_PERMISSION);

            return;
        }

        if (locationManager == null) {
            tv.setText("Location service unavailable");
            return;
        }

        stopLocation();

        bestLocation = null;

        boolean gpsEnabled = locationManager.isProviderEnabled(
                LocationManager.GPS_PROVIDER);

        boolean networkEnabled = locationManager.isProviderEnabled(
                LocationManager.NETWORK_PROVIDER);

        Log.i(TAG, "GPS enabled: " + gpsEnabled);
        Log.i(TAG, "Network enabled: " + networkEnabled);
        Log.i(TAG, "Precise permission: " + hasFinePermission());

        if (!gpsEnabled && !networkEnabled) {

            tv.setText("Please enable location services");

            startActivity(new Intent(
                    Settings.ACTION_LOCATION_SOURCE_SETTINGS));

            return;
        }

        tv.setText("Searching for location...");

        boolean started = false;

        try {

            if (gpsEnabled && hasFinePermission()) {

                locationManager.requestLocationUpdates(
                        LocationManager.GPS_PROVIDER,
                        2000,
                        0,
                        locationListener
                );

                started = true;
                Log.i(TAG, "GPS provider started");
            }

            if (networkEnabled) {

                locationManager.requestLocationUpdates(
                        LocationManager.NETWORK_PROVIDER,
                        2000,
                        0,
                        locationListener
                );

                started = true;
                Log.i(TAG, "Network provider started");
            }

            if (!started) {
                tv.setText("Precise location permission required");
            }

        } catch (Exception e) {

            Log.e(TAG, "Location request failed", e);

            tv.setText("Unable to request location");
        }
    }

    private long locationAge(Location location) {

        return (SystemClock.elapsedRealtimeNanos()
                - location.getElapsedRealtimeNanos())
                / 1000000L;
    }

    private void updateLocation(Location location) {

        if (location == null || tv == null || !isAdded()) {
            return;
        }

        if (locationAge(location) > MAX_AGE_MS) {
            return;
        }

        if (bestLocation != null
                && locationAge(bestLocation) <= MAX_AGE_MS
                && location.getElapsedRealtimeNanos()
                < bestLocation.getElapsedRealtimeNanos()) {
            return;
        }

        if (bestLocation == null
                || locationAge(bestLocation) > MAX_AGE_MS
                || location.getAccuracy() <= bestLocation.getAccuracy()
                || location.getElapsedRealtimeNanos()
                - bestLocation.getElapsedRealtimeNanos()
                > 10000000000L) {

            bestLocation = location;
        }

        String provider = LocationManager.GPS_PROVIDER.equals(
                bestLocation.getProvider()) ? "GPS" : "Network";

        tv.setText(String.format(
                Locale.US,
                "Lat: %.6f\nLong: %.6f\nAccuracy: %.0f m\nSource: %s",
                bestLocation.getLatitude(),
                bestLocation.getLongitude(),
                bestLocation.getAccuracy(),
                provider
        ));
    }

    private void shareLocation() {

        if (bestLocation == null
                || locationAge(bestLocation) > MAX_AGE_MS) {

            Toast.makeText(
                    requireContext(),
                    "Current location not available. Please get GPS again.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        String coordinates = String.format(
                Locale.US,
                "%.6f,%.6f",
                bestLocation.getLatitude(),
                bestLocation.getLongitude()
        );

        String shareMessage = String.format(
                Locale.US,
                "%s\nLatitude: %.6f\nLongitude: %.6f\n"
                        + "Accuracy: %.0f m\n"
                        + "Location age: %d s\n"
                        + "https://maps.google.com/?q=%s",
                getString(R.string.textIMLocationGPS),
                bestLocation.getLatitude(),
                bestLocation.getLongitude(),
                bestLocation.getAccuracy(),
                locationAge(bestLocation) / 1000,
                coordinates
        );

        Intent sharingIntent = new Intent(Intent.ACTION_SEND);

        sharingIntent.setType("text/plain");

        sharingIntent.putExtra(
                Intent.EXTRA_SUBJECT, "S.O.S. INFO");

        sharingIntent.putExtra(
                Intent.EXTRA_TEXT, shareMessage);

        startActivity(Intent.createChooser(
                sharingIntent,
                "SHARE GPS LOCATION VIA:"
        ));
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION && isAdded()) {

            if (hasFinePermission() || hasCoarsePermission()) {
                startLocation();
            } else {
                Toast.makeText(
                        requireContext(),
                        "Location permission denied",
                        Toast.LENGTH_LONG
                ).show();
            }
        }
    }

    private void stopLocation() {

        if (locationManager != null) {
            locationManager.removeUpdates(locationListener);
        }
    }

    @Override
    public void onStop() {
        stopLocation();
        super.onStop();
    }

    @Override
    public void onDestroyView() {

        stopLocation();

        tv = null;
        btnGetGps = null;
        btnSend = null;

        super.onDestroyView();
    }
}