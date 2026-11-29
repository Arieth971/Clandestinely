package com.example.clandestinely.ui.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.example.clandestinely.R;

public class AccessibilityFragment extends Fragment {

    private static final String PREFS = "settings";
    private static final String KEY_SCALE = "text_scale";
    private static final String KEY_THEME = "theme";

    public AccessibilityFragment() {
        super(R.layout.fragment_accessibility);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);

        view.findViewById(R.id.btnBack).setOnClickListener(v ->
                requireActivity().getOnBackPressedDispatcher().onBackPressed());

        // ---- Text size ----
        LinearLayout sizeBox = view.findViewById(R.id.sizeContainer);
        String[] sizeNames = {getString(R.string.size_small), getString(R.string.size_medium), getString(R.string.size_large)};        float[] scales = {0.8f, 0.9f, 1.2f};
        int[] previewDp = {14, 16, 22};   // dp, so each option shows its own size
        float currentScale = prefs.getFloat(KEY_SCALE, 0.9f);

        for (int i = 0; i < sizeNames.length; i++) {
            final float scale = scales[i];
            boolean selected = Math.abs(currentScale - scale) < 0.01f;
            View row = addRow(sizeBox, sizeNames[i], previewDp[i], selected);
            row.setOnClickListener(v -> {
                if (Math.abs(currentScale - scale) < 0.01f) return;
                prefs.edit().putFloat(KEY_SCALE, scale).apply();
                requireActivity().recreate();   // reload the screen with the new size
            });
        }

        // ---- Theme ----
        LinearLayout themeBox = view.findViewById(R.id.themeContainer);
        String[] themeNames = {getString(R.string.theme_dark), getString(R.string.theme_light)};        String[] themeCodes = {"dark", "light"};
        String currentTheme = prefs.getString(KEY_THEME, "dark");

        for (int i = 0; i < themeNames.length; i++) {
            final String code = themeCodes[i];
            View row = addRow(themeBox, themeNames[i], 0, code.equals(currentTheme));
            row.setOnClickListener(v -> {
                if (code.equals(currentTheme)) return;
                prefs.edit().putString(KEY_THEME, code).apply();
                AppCompatDelegate.setDefaultNightMode(code.equals("light")
                        ? AppCompatDelegate.MODE_NIGHT_NO
                        : AppCompatDelegate.MODE_NIGHT_YES);
            });
        }
    }

    // Adds one tick-row to a container. sizeDp of 0 means "use the default size".
    private View addRow(LinearLayout parent, String label, int sizeDp, boolean selected) {
        View row = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_option_row, parent, false);
        TextView text = row.findViewById(R.id.tvOption);
        text.setText(label);
        if (sizeDp > 0) text.setTextSize(TypedValue.COMPLEX_UNIT_DIP, sizeDp);
        row.findViewById(R.id.tvTick).setVisibility(selected ? View.VISIBLE : View.INVISIBLE);
        parent.addView(row);
        return row;
    }
}