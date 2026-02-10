package com.example.project;

import static android.content.ContentValues.TAG;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;

import com.example.project.databinding.ActivityMapsBinding;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.LocationSource;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MapStyleOptions;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolygonOptions;
import com.google.android.gms.tasks.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.maps.android.PolyUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;

public class MapsActivity extends Fragment implements OnMapReadyCallback, ActivityCompat.OnRequestPermissionsResultCallback {
    private GoogleMap mMap;
    private ActivityMapsBinding binding;

    private final LatLng defaultLocation = new LatLng(32.015556, 35.869722); // University of Jordan coordinates
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;
    private static final String LOCATION_PERMISSION = Manifest.permission.ACCESS_FINE_LOCATION;
    private FusedLocationProviderClient fusedLocationClient;
    // ... (Other variables like mapTypes and currentMapTypeIndex)
    private TextView locationStatus;
    private Location currentLocation;

    private Button findme;
    private Button zoomIn;
    private Button zoomOut;
    private ImageButton yourlocation,ujarea;
    private Button btnAddMarker;
    private Button lastloca;
    private Boolean mLocationPermissionsGranted = false;

    private FloatingActionButton floatingActionButton;

    private int currentMapTypeIndex = 0;
    private final int[] mapTypes = {
            GoogleMap.MAP_TYPE_NORMAL,
            GoogleMap.MAP_TYPE_SATELLITE,
            GoogleMap.MAP_TYPE_TERRAIN,
            GoogleMap.MAP_TYPE_HYBRID,
            GoogleMap.MAP_TYPE_NONE
    };


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_maps, container, false);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());

        //zoomIn = view.findViewById(R.id.btn_zoom_in);
        //zoomOut = view.findViewById(R.id.btn_zoom_out);



        yourlocation = view.findViewById(R.id.yourlocation);
        ujarea = view.findViewById(R.id.ujarea);
        floatingActionButton = view.findViewById(R.id.floatingActionButton);

        // Obtain the SupportMapFragment and get notified when the map is ready to be used.
        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        setupButtons();
        return view;
    }

    private void getLastLocation() {
        new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                for (Location location : locationResult.getLocations()) {
                    currentLocation = location;
                    if (mMap != null) {
                        updateMapWithCurrentLocation();
                    }
                }
            }
        };


        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat
                .checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        Task<Location> task = fusedLocationClient.getLastLocation();

        mMap.setMyLocationEnabled(true);
        task.addOnSuccessListener(location -> {
            if (location != null) {
                currentLocation = location;
                if (mMap != null) {
                    updateMapWithCurrentLocation();
                    // Move camera to current location
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(
                            new LatLng(currentLocation.getLatitude(), currentLocation.getLongitude()), 17));
                }
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(requireContext(),"Failed to get location", Toast.LENGTH_SHORT).show();
            Log.e("MapsFragment", "Location request failed", e);
        });


    }

    private void setupButtons(){

        floatingActionButton.setOnClickListener(view -> switchMapType()) ;


        yourlocation.setOnClickListener(view ->{
            getLastLocation();

        });

        ujarea.setOnClickListener(view -> updateMapWithCurrentLocation());

/*
        zoomIn.setOnClickListener(view -> {
            if (mMap != null) {
                mMap.animateCamera(CameraUpdateFactory.zoomIn());
            }

        });


        zoomOut.setOnClickListener(view -> {
            if (mMap != null){
                mMap.animateCamera(CameraUpdateFactory.zoomOut());
            }
        });

 */


    }




    private void updateMapWithCurrentLocation() {

        if (currentLocation != null) {
            LatLng currentLatLng = new LatLng(currentLocation.getLatitude(), currentLocation.getLongitude());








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

            PolygonOptions borderOptions = new PolygonOptions()
                    .addAll(borderCoordinates)
                    .strokeWidth(8) // Adjust width as needed
                    .strokeColor(borderColor).fillColor(Color.argb(10, 0, 255, 0));

            mMap.addPolygon(borderOptions);

            // Zoom in to the University of Jordan area
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 15)); // Adjust zoom level as needed
        }

    }



    private void switchMapType() {
        if (mMap != null) {
            currentMapTypeIndex = (currentMapTypeIndex + 1) % mapTypes.length;
            mMap.setMapType(mapTypes[currentMapTypeIndex]);

            // Display a message indicating the current map type
            String mapTypeName;
            switch (mapTypes[currentMapTypeIndex]) {
                case GoogleMap.MAP_TYPE_NORMAL:
                    mapTypeName = "Normal Map";
                    break;
                case GoogleMap.MAP_TYPE_SATELLITE:
                    mapTypeName = "Satellite Map";
                    break;
                case GoogleMap.MAP_TYPE_TERRAIN:
                    mapTypeName = "Terrain Map";
                    break;
                case GoogleMap.MAP_TYPE_HYBRID:
                    mapTypeName = "Hybrid Map";
                    break;
                case GoogleMap.MAP_TYPE_NONE:
                    mapTypeName = "No Map";
                    break;
                default:
                    mapTypeName = "Unknown Map Type";
            }
            Toast.makeText(requireContext(), "Switched to " + mapTypeName, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.setMapType(GoogleMap.MAP_TYPE_HYBRID);
        mMap.setMapStyle(MapStyleOptions.loadRawResourceStyle(requireContext(), R.raw.map_style));



        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 10));
        mMap.addMarker(new MarkerOptions().position(defaultLocation).
                icon(BitmapDescriptorFactory.fromBitmap(getBitmapFromDrawable(R.drawable.mymarker)))
                .draggable(true)
                .anchor(0.5f,0.4f).title("My Current Location"));


        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            getLastLocation();
        } else {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        }

        mMap.setBuildingsEnabled(true);
       // mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);
       // mMap.getUiSettings().setMyLocationButtonEnabled(true);
        mMap.getUiSettings().isScrollGesturesEnabledDuringRotateOrZoom();
        mMap.getUiSettings().setMapToolbarEnabled(false);

        mMap.setMapType(mapTypes[currentMapTypeIndex]);
    }
    private Bitmap getBitmapFromDrawable(int resId) {
        Bitmap bitmap = null;
        Drawable drawable = ResourcesCompat.getDrawable(getResources(), resId, null);
        if (drawable != null) {
            bitmap = Bitmap.createBitmap(48, 120, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
            drawable.draw(canvas);
        }
        return bitmap;
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                    mMap.setMyLocationEnabled(true);
                }
            } else {
                Toast.makeText(requireContext(), "Permission denied. Cannot show location.", Toast.LENGTH_SHORT).show();
            }
        }
    }
}