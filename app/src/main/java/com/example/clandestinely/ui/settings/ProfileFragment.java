package com.example.clandestinely.ui.settings;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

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
        TextView tvInitial = view.findViewById(R.id.tvAvatarInitial);
        TextView tvName = view.findViewById(R.id.tvName);
        TextView tvEmail = view.findViewById(R.id.tvEmail);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        boolean isGuest = user == null || user.isAnonymous();

        if (isGuest) {
            tvInitial.setText("G");
            tvName.setText(R.string.profile_guest);
            tvEmail.setText(R.string.profile_guest_hint);
        } else {
            String name = user.getDisplayName();
            String email = user.getEmail();
            if (name == null || name.trim().isEmpty()) {
                // No Google name: uses part of the email before the @
                name = (email != null && email.contains("@"))
                        ? email.substring(0, email.indexOf('@'))
                        : getString(R.string.profile_guest);
            }
            name = name.trim();
            tvInitial.setText(name.substring(0, 1).toUpperCase());
            tvName.setText(name);
            if (email != null) {
                tvEmail.setText(email);
            } else {
                tvEmail.setVisibility(View.GONE);
            }
        }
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