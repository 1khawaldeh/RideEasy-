package com.example.project;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

public class SettingFragment extends Fragment {

    ImageView backSetting, muneButton, info_scan, userMenu;
    ImageButton scan;
    TextView scaninfoText;
    private boolean isLastLayout = false;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view;
        if (isLastLayout) {
            view = inflater.inflate(R.layout.fragment_home_page, container, false);
        } else {
            view = inflater.inflate(R.layout.setting_layout, container, false);
        }

        // Initialize views from the fragment's layout
        backSetting = view.findViewById(R.id.backSetting);

        // Initialize views from the activity's layout
        muneButton = requireActivity().findViewById(R.id.muneButton);
        userMenu = requireActivity().findViewById(R.id.userMenu);
        info_scan = requireActivity().findViewById(R.id.info_scan);
        scaninfoText = requireActivity().findViewById(R.id.scaninfoText);
        scan = requireActivity().findViewById(R.id.scan);

        // Set visibility based on isLastLayout


        // Set the click listener for backSetteing
        backSetting.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isLastLayout) {
                    // Handle back button for last layout
                    FragmentManager fragmentManager = getChildFragmentManager();
                    if (fragmentManager.getBackStackEntryCount() > 0) {
                        fragmentManager.popBackStack();
                    } else {
                        // Handle the case where there's nothing to go back to
                        // For example, finish the activity or navigate to a default fragment
                    }
                } else {
                    // Navigate back to HomeFragment
                    navigateToHomePage();
                    // Set visibility for views in the activity's layout
                    muneButton.setVisibility(View.VISIBLE);
                    info_scan.setVisibility(View.VISIBLE);
                    scaninfoText.setVisibility(View.VISIBLE);
                    scan.setVisibility(View.VISIBLE);
                    userMenu.setVisibility(View.VISIBLE);
                }
            }
        });

        return view;
    }

    private void navigateToHomePage() {
        // Get the FragmentManager
        FragmentManager fragmentManager = getParentFragmentManager();

        // Create an instance of HomeFragment
        HomeFragment homeFragment = new HomeFragment();

        // Start a FragmentTransaction
        FragmentTransaction transaction = fragmentManager.beginTransaction();

        // Replace the current fragment with HomeFragment
        transaction.replace(R.id.contenir, homeFragment);

        // Add the transaction to the back stack (optional)
        transaction.addToBackStack(null);

        // Commit the transaction
        transaction.commit();
    }

    public void setLastLayout(boolean lastLayout) {
        isLastLayout = lastLayout;
    }
}



