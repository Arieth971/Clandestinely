package com.example.clandestinely.ui.settings;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.clandestinely.R;

public class ProfileFragment extends Fragment {

    public ProfileFragment() {
        super(R.layout.fragment_profile);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.findViewById(R.id.rowSavedLocations).setOnClickListener(v -> open(new SavedLocationsFragment()));
        view.findViewById(R.id.rowLanguage).setOnClickListener(v -> open(new LanguageFragment()));
        view.findViewById(R.id.rowHealth).setOnClickListener(v -> open(new HealthSensitivitiesFragment()));
        view.findViewById(R.id.rowAccessibility).setOnClickListener(v -> open(new AccessibilityFragment()));
    }

    private void open(Fragment fragment) {
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit();
    }
}