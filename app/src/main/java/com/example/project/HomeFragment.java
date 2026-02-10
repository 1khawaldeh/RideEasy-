package com.example.project;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;


public class HomeFragment extends Fragment {

    private DrawerLayout mainDrawerLayout;
    private NavigationView mainNavigationView;
    private DrawerLayout catMenuDrawerLayout;
    private BottomNavigationView bottomNavigationView;

    private Button findeNearst;
    ImageButton scan;
    ImageView info_scan,muneButton,userMenu;
    TextView scaninfoText;
    FrameLayout contenir;



    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home_page, container, false);

        mainDrawerLayout = view.findViewById(R.id.main_drawer_layout);
        catMenuDrawerLayout = view.findViewById(R.id.cat_menu);
        ImageView menuButton = view.findViewById(R.id.userMenu);
        ImageView categoryMenuButton = view.findViewById(R.id.muneButton);
        bottomNavigationView = view.findViewById(R.id.bottomNavigationView);
        mainNavigationView = view.findViewById(R.id.nav_view_main);

        contenir = view.findViewById(R.id.contenir);










        scan = view.findViewById(R.id.scan);
        info_scan = view.findViewById(R.id.info_scan);
        scaninfoText=view.findViewById(R.id.scaninfoText);
        muneButton=view.findViewById(R.id.muneButton);
        userMenu=view.findViewById(R.id.userMenu);




        scan.setOnClickListener(v->
        {
            scanCode();


        });




        menuButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mainDrawerLayout.openDrawer(GravityCompat.END);
            }
        });

        categoryMenuButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                catMenuDrawerLayout.openDrawer(GravityCompat.START);
            }
        });

        setupNavigationDrawer();




        setupBottomNavigation();

        return view;
    }

    private void scanCode() {

        ScanOptions options = new ScanOptions();
        options.setPrompt("Volume up to flash on");
        options.setBeepEnabled(true);
        options.setOrientationLocked(true);
        options.setCaptureActivity(CapureAct.class);
        barcodeLauncher.launch(options);


    }
    ActivityResultLauncher<ScanOptions> barcodeLauncher = registerForActivityResult(new ScanContract(), result -> {
        if (result.getContents() == null) {

            AlertDialog.Builder builder = new AlertDialog.Builder(HomeFragment.this.getContext());
            builder.setTitle("Scan Cancelled");
            builder.setMessage("Scan Cancelled");
            builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int i) {

                    dialog.dismiss();

                }


            }).show();
        }
    });


    private void setupBottomNavigation() {
        // Initialize Fragments here
        MapsActivity MapsActivity = new MapsActivity();
        home home = new home(); // Renamed from 'home'
        socialFragment socialFragment = new socialFragment();
        // Renamed from 'socialFragment'
        getChildFragmentManager().beginTransaction()
                .replace(R.id.contenir, MapsActivity) // Renamed to 'fragmentContainer'
                .addToBackStack(null) // Optional: Add to back stack if needed
                .commit();
        bottomNavigationView.setVisibility(View.INVISIBLE);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            Fragment selectedFragment = null;

            if (itemId == R.id.socialNav) {
                selectedFragment = socialFragment;
            } else if (itemId == R.id.map) {
                selectedFragment = MapsActivity;
                bottomNavigationView.setVisibility(View.INVISIBLE);
            } else if (itemId == R.id.home) {
                selectedFragment = home;
            }

            if (selectedFragment != null) {
                getChildFragmentManager().beginTransaction()
                        .replace(R.id.contenir, selectedFragment)
                        .commit();
            }

            return true;
        });
    }


    private void setupNavigationDrawer() {
        // Initialize Fragments here
        PaymentFragment paymentFragment = new PaymentFragment();
        //SupportFragment supportFragment = new SupportFragment();
       // HelpFragment helpFragment = new HelpFragment();
        //ShareFragment shareFragment = new ShareFragment();
        SettingFragment settingFragment = new SettingFragment();
        LogoutFragment logoutFragment = new LogoutFragment();

        // Set the initial fragment
        getChildFragmentManager().beginTransaction()
                .replace(R.id.contenir, paymentFragment)
                .addToBackStack(null)
                .commit();

        // Handle navigation item clicks
        mainNavigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {
                int itemId = menuItem.getItemId();
                Fragment selectedFragment = null;

                if (itemId == R.id.Payment) {
                    selectedFragment = paymentFragment;
                    scan.setVisibility(View.INVISIBLE);
                    info_scan.setVisibility(View.INVISIBLE);
                    scaninfoText.setVisibility(View.INVISIBLE);
                    muneButton.setVisibility(View.INVISIBLE);
                    userMenu.setVisibility(View.INVISIBLE);

                } else if (itemId == R.id.support) {
                    //selectedFragment = supportFragment;
                } else if (itemId == R.id.help) {
                    //selectedFragment = helpFragment;
                } else if (itemId == R.id.share) {
                    //selectedFragment = shareFragment;
                } else if (itemId == R.id.setting) {
                    selectedFragment = settingFragment;
                    scan.setVisibility(View.INVISIBLE);
                    info_scan.setVisibility(View.INVISIBLE);
                    scaninfoText.setVisibility(View.INVISIBLE);
                    muneButton.setVisibility(View.INVISIBLE);
                    userMenu.setVisibility(View.INVISIBLE);


                } else if (itemId == R.id.logout) {
                    logout();

                }

                if (selectedFragment != null) {
                    getChildFragmentManager().beginTransaction()
                            .replace(R.id.contenir, selectedFragment)
                            .commit();
                }
                mainDrawerLayout.closeDrawer(GravityCompat.END);
                return true;
            }
        });
    }


    private void logout() {
        // Navigate back to MainActivity and set content to SignInFragment
        Intent intent = new Intent(getActivity(), MainActivity.class);
        intent.putExtra("showSignIn", true); // Add an extra to signal to show SignInFragment
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // Clear the activity stack
        startActivity(intent);
    }
}