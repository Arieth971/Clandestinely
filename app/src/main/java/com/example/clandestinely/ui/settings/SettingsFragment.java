package com.example.clandestinely.ui.settings;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.clandestinely.R;
import com.example.clandestinely.data.model.AlertPrefs;
import com.example.clandestinely.data.model.UserProfile;
import com.example.clandestinely.ui.signin.SignInActivity;
import com.example.clandestinely.ui.theme.TextSizeHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputLayout;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import java.util.Locale;

/**
 * M6 Settings (Profile tab): which weather alerts to get, rain warning time and quiet hours
 * (FR2.3), app language and text size (FR6.3), and sign-out.
 */
public class SettingsFragment extends Fragment {

    /** Rain warning choices in minutes. FR2.1 default is 60. */
    private static final int[] LEAD_MINUTES = {30, 60, 90, 120};

    /** Same values as UserSettings.language. */
    private static final String LANGUAGE_EN = "en";
    private static final String LANGUAGE_MS = "ms";

    private SettingsViewModel viewModel;
    private MaterialSwitch switchRain, switchHeat, switchHaze;
    private TextInputLayout leadLayout;
    private MaterialAutoCompleteTextView leadTime;
    private MaterialButton quietStart, quietEnd, quietClear;
    private TextView guestNote;

    /** The prefs currently on screen. Edited in place, then saved. */
    private AlertPrefs prefs = new AlertPrefs();

    public static SettingsFragment newInstance() {
        return new SettingsFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        guestNote = view.findViewById(R.id.settings_guest_note);
        switchRain = view.findViewById(R.id.settings_switch_rain);
        switchHeat = view.findViewById(R.id.settings_switch_heat);
        switchHaze = view.findViewById(R.id.settings_switch_haze);
        leadLayout = view.findViewById(R.id.settings_lead_layout);
        leadTime = view.findViewById(R.id.settings_lead_time);
        quietStart = view.findViewById(R.id.settings_quiet_start);
        quietEnd = view.findViewById(R.id.settings_quiet_end);
        quietClear = view.findViewById(R.id.settings_quiet_clear);

        String[] leadLabels = new String[LEAD_MINUTES.length];
        for (int i = 0; i < LEAD_MINUTES.length; i++) {
            leadLabels[i] = getString(R.string.settings_lead_minutes, LEAD_MINUTES[i]);
        }
        leadTime.setSimpleItems(leadLabels);

        viewModel = new ViewModelProvider(this).get(SettingsViewModel.class);
        setUpDisplay(view);
        setUpSignOut(view);
        viewModel.getProfile().observe(getViewLifecycleOwner(), this::showProfile);
        viewModel.getSaveFailed().observe(getViewLifecycleOwner(), failed -> {
            if (Boolean.TRUE.equals(failed)) {
                Toast.makeText(requireContext(), R.string.settings_save_failed, Toast.LENGTH_SHORT).show();
                viewModel.onSaveErrorShown();
            }
        });
    }

    /** Fills the screen from the profile, then hooks up the listeners (so filling it doesn't save). */
    private void showProfile(UserProfile profile) {
        boolean editable = !profile.isGuest();
        prefs = profile.getAlertPrefs() != null ? profile.getAlertPrefs() : new AlertPrefs();

        guestNote.setVisibility(editable ? View.GONE : View.VISIBLE);
        for (View v : new View[]{switchRain, switchHeat, switchHaze, leadLayout, quietStart, quietEnd, quietClear}) {
            v.setEnabled(editable);
        }

        switchRain.setOnCheckedChangeListener(null);
        switchHeat.setOnCheckedChangeListener(null);
        switchHaze.setOnCheckedChangeListener(null);
        switchRain.setChecked(prefs.getRain());
        switchHeat.setChecked(prefs.getHeat());
        switchHaze.setChecked(prefs.getHaze());
        leadTime.setText(getString(R.string.settings_lead_minutes, prefs.getRainLeadMinutes()), false);
        showQuietHours();

        if (!editable) return;

        switchRain.setOnCheckedChangeListener((b, checked) -> {
            prefs.setRain(checked);
            save();
        });
        switchHeat.setOnCheckedChangeListener((b, checked) -> {
            prefs.setHeat(checked);
            save();
        });
        switchHaze.setOnCheckedChangeListener((b, checked) -> {
            prefs.setHaze(checked);
            save();
        });
        leadTime.setOnItemClickListener((parent, item, position, id) -> {
            prefs.setRainLeadMinutes(LEAD_MINUTES[position]);
            save();
        });
        quietStart.setOnClickListener(v -> pickTime(prefs.getQuietStart(), true));
        quietEnd.setOnClickListener(v -> pickTime(prefs.getQuietEnd(), false));
        quietClear.setOnClickListener(v -> {
            prefs.setQuietStart(null);
            prefs.setQuietEnd(null);
            showQuietHours();
            save();
        });
    }

    private void showQuietHours() {
        quietStart.setText(prefs.getQuietStart() != null ? prefs.getQuietStart() : getString(R.string.settings_quiet_off));
        quietEnd.setText(prefs.getQuietEnd() != null ? prefs.getQuietEnd() : getString(R.string.settings_quiet_off));
    }

    /** Opens a 24-hour time picker. Quiet hours only work once both start and end are set. */
    private void pickTime(@Nullable String current, boolean isStart) {
        int hour = isStart ? 23 : 7;   // suggested 23:00–07:00 when nothing is set yet
        int minute = 0;
        if (current != null && current.matches("\\d{2}:\\d{2}")) {
            hour = Integer.parseInt(current.substring(0, 2));
            minute = Integer.parseInt(current.substring(3));
        }
        MaterialTimePicker picker = new MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_24H)
                .setHour(hour)
                .setMinute(minute)
                .setTitleText(isStart ? R.string.settings_quiet_start : R.string.settings_quiet_end)
                .build();
        picker.addOnPositiveButtonClickListener(v -> {
            String time = String.format(Locale.US, "%02d:%02d", picker.getHour(), picker.getMinute());
            if (isStart) {
                prefs.setQuietStart(time);
            } else {
                prefs.setQuietEnd(time);
            }
            showQuietHours();
            save();
        });
        picker.show(getChildFragmentManager(), "quiet_time");
    }

    private void save() {
        viewModel.saveAlertPrefs(prefs);
    }

    /** Language and text size (FR6.3). Saved on the phone, so guests can change them too. */
    private void setUpDisplay(View view) {
        MaterialButtonToggleGroup languageGroup = view.findViewById(R.id.settings_language_group);
        MaterialButtonToggleGroup textSizeGroup = view.findViewById(R.id.settings_text_size_group);

        languageGroup.check(LANGUAGE_MS.equals(currentLanguage())
                ? R.id.settings_language_ms : R.id.settings_language_en);
        textSizeGroup.check(TextSizeHelper.LARGE.equals(TextSizeHelper.get(requireContext()))
                ? R.id.settings_text_large : R.id.settings_text_normal);

        languageGroup.addOnButtonCheckedListener((group, id, checked) -> {
            if (!checked) return;
            String language = id == R.id.settings_language_ms ? LANGUAGE_MS : LANGUAGE_EN;
            if (language.equals(currentLanguage())) return;
            viewModel.saveDisplaySettings(language, TextSizeHelper.get(requireContext()));
            // Switches the whole app and remembers it; the screen reloads in the new language.
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(language));
        });

        textSizeGroup.addOnButtonCheckedListener((group, id, checked) -> {
            if (!checked) return;
            String textSize = id == R.id.settings_text_large ? TextSizeHelper.LARGE : TextSizeHelper.NORMAL;
            if (textSize.equals(TextSizeHelper.get(requireContext()))) return;
            TextSizeHelper.set(requireContext(), textSize);
            viewModel.saveDisplaySettings(currentLanguage(), textSize);
            requireActivity().recreate();   // reload so the new size applies
        });
    }

    /** Sign out: confirm first (guests lose their account for good), then go to the sign-in screen. */
    private void setUpSignOut(View view) {
        MaterialButton signOut = view.findViewById(R.id.settings_sign_out);

        signOut.setOnClickListener(v -> {
            UserProfile profile = viewModel.getProfile().getValue();
            boolean guest = profile == null || profile.isGuest();
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.settings_sign_out_title)
                    .setMessage(guest ? R.string.settings_sign_out_guest_message
                            : R.string.settings_sign_out_message)
                    .setNegativeButton(android.R.string.cancel, null)
                    .setPositiveButton(R.string.settings_sign_out,
                            (dialog, which) -> viewModel.signOut(requireContext().getApplicationContext()))
                    .show();
        });

        viewModel.getSigningOut().observe(getViewLifecycleOwner(), running -> {
            boolean busy = Boolean.TRUE.equals(running);
            signOut.setEnabled(!busy);
            signOut.setText(busy ? R.string.settings_signing_out : R.string.settings_sign_out);
        });

        viewModel.getSignedOut().observe(getViewLifecycleOwner(), done -> {
            if (!Boolean.TRUE.equals(done)) return;
            // Clear the back stack so Back can't return to the signed-in screens.
            Intent intent = new Intent(requireContext(), SignInActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    /** The language the app is showing right now: "ms" or "en". */
    private String currentLanguage() {
        String shown = getResources().getConfiguration().getLocales().get(0).getLanguage();
        return LANGUAGE_MS.equals(shown) ? LANGUAGE_MS : LANGUAGE_EN;
    }
}
