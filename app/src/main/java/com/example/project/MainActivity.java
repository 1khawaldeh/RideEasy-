package com.example.project;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.model.LatLng;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

public class MainActivity extends AppCompatActivity {



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.get_started);




    }






/*
    private void setupBottomNavigation() {
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        getSupportFragmentManager().beginTransaction().replace(R.id.contenir, socialFragment).commit();

        bottomNavigationView.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();
                if (itemId == R.id.socialNav) {
                    getSupportFragmentManager().beginTransaction().replace(R.id.contenir, socialFragment).commit();
                } else if (itemId == R.id.map) {
                    getSupportFragmentManager().beginTransaction().replace(R.id.contenir, mapsFragment).commit();
                } else if (itemId == R.id.home) {
                    getSupportFragmentManager().beginTransaction().replace(R.id.contenir, home).commit();
                }
                return true;
            }
        });
    }

        @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // Add a marker in Sydney and move the camera
        LatLng uj = new LatLng(32.015556, 35.869722);
        mMap.addMarker(new MarkerOptions().position(uj).title("Marker in Sydney"));
        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(

                uj, 15));

    }



 */



    public void onTankyou(View v){


        setContentView(R.layout.thank_you);

    }
    public void onLetsGo(View v) {

        setContentView(R.layout.sign_in);
    }

   public void getStarted(View v){
                setContentView(R.layout.sign_up);

            }

    public void signUpgo(View v){

        setContentView(R.layout.sign_up2);

    }
    public void backSignup(View v){

        setContentView(R.layout.get_started);

    }
    public void backSignup2(View v){

        setContentView(R.layout.sign_up);


    }



    public void onHome(View v){
        FragmentManager fragmentManager = getSupportFragmentManager();
        HomeFragment fragment = new HomeFragment();
        fragmentManager.beginTransaction().add(R.id.main_drawer_layout, fragment).commit();
        setContentView(R.layout.activity_main);
    }
}

