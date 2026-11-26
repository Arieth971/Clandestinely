package com.example.clandestinely.ui.settings;

import static androidx.core.content.ContentProviderCompat.requireContext;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;
import androidx.fragment.app.Fragment;

import com.example.clandestinely.R;

public class LanguageFragment extends Fragment {

    private static final String PREFS = "settings";
    private static final String KEY_LANGUAGE = "language";

    private TextView tickEnglish;
    private TextView tickMalay;
    private String current;

    public LanguageFragment() {
        super(R.layout.fragment_language);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        current = prefs.getString(KEY_LANGUAGE, "en");

        tickEnglish = view.findViewById(R.id.tickEnglish);
        tickMalay = view.findViewById(R.id.tickMalay);
        showTick();

        view.findViewById(R.id.btnBack).setOnClickListener(v ->
                requireActivity().getOnBackPressedDispatcher().onBackPressed());
        view.findViewById(R.id.rowEnglish).setOnClickListener(v ->
                askToChange("en", getString(R.string.language_english)));
        view.findViewById(R.id.rowMalay).setOnClickListener(v ->
                askToChange("ms", getString(R.string.language_malay)));
    }

    private void showTick() {
        tickEnglish.setVisibility(current.equals("en") ? View.VISIBLE : View.INVISIBLE);
        tickMalay.setVisibility(current.equals("ms") ? View.VISIBLE : View.INVISIBLE);
    }

    private void askToChange(String newCode, String newName) {
        if (newCode.equals(current)) return;
        String oldName = current.equals("en")
                ? getString(R.string.language_english)
                : getString(R.string.language_malay);

        new AlertDialog.Builder(requireContext())
                .setMessage(getString(R.string.language_change_confirm, oldName, newName))
                .setNegativeButton(R.string.dialog_no, null)
                .setPositiveButton(R.string.dialog_yes, (dialog, which) -> {
                    requireContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                            .edit().putString(KEY_LANGUAGE, newCode).apply();
                    current = newCode;
                    showTick();
                    AppCompatDelegate.setApplicationLocales(
                            LocaleListCompat.forLanguageTags(newCode));
                })
                .show();
    }
}