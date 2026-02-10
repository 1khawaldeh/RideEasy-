package com.example.project;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.location.LocationRequest;
import android.os.Build;
import android.os.Bundle;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.gms.tasks.Task;
import com.google.maps.android.PolyUtil;

import java.util.ArrayList;
import java.util.List;

public class MapsFragment extends Fragment {

    private static final int FINE_PERMISSION_CODE = 1;
    private static final long UPDATE_INTERVAL_MILLIS = 10000; // 10 seconds
    private static final long FASTEST_UPDATE_INTERVAL_MILLIS = 5000; // 5 seconds

    private static final LatLng UJ_LOCATION = new LatLng(32.015556, 35.869722); // University of Jordan coordinates

    private Location currentLocation;
    private GoogleMap myMap;
    private FusedLocationProviderClient fusedLocationProviderClient;
    private LocationRequest locationRequest;



    private OnMapReadyCallback callback = new OnMapReadyCallback() {
        @Override
        public void onMapReady(@NonNull GoogleMap googleMap) {
            myMap = googleMap;
            // No need to check for currentLocation here, it will be handled in the LocationCallback
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_maps, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(requireActivity());

        SupportMapFragment mapFragment =
                (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(callback);
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY)
                    .setMinUpdateIntervalMillis(FASTEST_UPDATE_INTERVAL_MILLIS)
                    .build();
        }

        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            getLastLocation();
        } else {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, FINE_PERMISSION_CODE);
        }

    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == FINE_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getLastLocation();
            } else {
                Toast.makeText(requireContext(), "Permission Denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void getLastLocation() {
        LocationCallback locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                for (Location location : locationResult.getLocations()) {
                    currentLocation = location;
                    if (myMap != null) {
                        updateMapWithCurrentLocation();
                    }
                }
            }
        };

        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }


        Task<Location> task = fusedLocationProviderClient.getLastLocation();
        task.addOnSuccessListener(location -> {
            if (location != null) {
                currentLocation = location;
                if (myMap != null) {
                    updateMapWithCurrentLocation();
                    // Move camera to current location
                    myMap.animateCamera(CameraUpdateFactory.newLatLngZoom(
                            new LatLng(currentLocation.getLatitude(), currentLocation.getLongitude()), 15));
                }
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(requireContext(), "Failed to get location", Toast.LENGTH_SHORT).show();
            Log.e("MapsFragment", "Location request failed", e);
        });
    }

    private void updateMapWithCurrentLocation() {
        if (currentLocation != null) {
            LatLng currentLatLng = new LatLng(currentLocation.getLatitude(), currentLocation.getLongitude());

            // Add your current location marker
            myMap.addMarker(new MarkerOptions()
                    .position(currentLatLng)
                    .title("Your Current Location")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));



            // Add line border around University of Jordan
            List<LatLng> borderCoordinates = new ArrayList<>();
            borderCoordinates.add(new LatLng(32.017778, 35.866389)); // Starting point
            borderCoordinates.add(new LatLng(32.022778, 35.874167)); // Next point
            borderCoordinates.add(new LatLng(32.021667, 35.875833)); // Next point
            borderCoordinates.add(new LatLng(32.017778, 35.874444)); // Next point
            borderCoordinates.add(new LatLng(32.01, 35.877222)); // Next point
            borderCoordinates.add(new LatLng(32.005556, 35.876944)); // Next point
            borderCoordinates.add(new LatLng(32.006389, 35.873056)); // Next point
            borderCoordinates.add(new LatLng(32.013056, 35.87)); // Next point
            // ... add more points to define the border ...
            borderCoordinates.add(new LatLng(32.017778, 35.866389)); // Close the border


            // Check if current location is inside the border
            boolean isInsideBorder = PolyUtil.containsLocation(
                    new LatLng(currentLocation.getLatitude(), currentLocation.getLongitude()),
                    borderCoordinates,
                    true // geodesic
            );

            // Set border color based on location
            int borderColor = isInsideBorder ? Color.GREEN : Color.RED;

            PolylineOptions borderOptions = new PolylineOptions()
                    .addAll(borderCoordinates)
                    .width(8) // Adjust width as needed
                    .color(borderColor);
            myMap.addPolyline(borderOptions);

            // Zoom in to the University of Jordan area
            myMap.animateCamera(CameraUpdateFactory.newLatLngZoom(UJ_LOCATION, 15)); // Adjust zoom level as needed
        }
    }
}