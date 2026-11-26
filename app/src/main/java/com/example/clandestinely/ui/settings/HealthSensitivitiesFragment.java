package com.example.clandestinely.ui.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.clandestinely.R;

public class HealthSensitivitiesFragment extends Fragment {

    private static final String PREFS = "settings";

    public HealthSensitivitiesFragment() {
        super(R.layout.fragment_health);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.btnBack).setOnClickListener(v ->
                requireActivity().getOnBackPressedDispatcher().onBackPressed());

        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        setup(view, prefs, R.id.rowHeat, R.id.checkHeat, "health_heat");
        setup(view, prefs, R.id.rowBreathing, R.id.checkBreathing, "health_breathing");
        setup(view, prefs, R.id.rowAllergy, R.id.checkAllergy, "health_allergy");
        setup(view, prefs, R.id.rowUv, R.id.checkUv, "health_uv");
    }

    // Loads the saved tick for one row, and saves it again every time the row is tapped.
    private void setup(View view, SharedPreferences prefs, int rowId, int checkId, String key) {
        View row = view.findViewById(rowId);
        CheckBox box = view.findViewById(checkId);
        box.setChecked(prefs.getBoolean(key, false));
        row.setOnClickListener(v -> {
            box.toggle();
            prefs.edit().putBoolean(key, box.isChecked()).apply();
        });
    }
}