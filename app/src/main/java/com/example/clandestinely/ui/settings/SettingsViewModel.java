package com.example.clandestinely.ui.settings;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.clandestinely.auth.AuthRepository;
import com.example.clandestinely.data.model.AlertPrefs;
import com.example.clandestinely.data.model.UserProfile;
import com.example.clandestinely.data.model.UserSettings;
import com.example.clandestinely.data.repository.UserRepository;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * M6 Settings screen: loads the user's alert preferences and saves changes (FR2.3),
 * backs up language and text size (FR6.3), and signs the user out.
 * AlertCheckWorker and AlertMessagingService read the same users/{uid}.alertPrefs,
 * so a change here applies to the next alert.
 */
public class SettingsViewModel extends ViewModel {

    private final UserRepository users = new UserRepository();
    private final MutableLiveData<UserProfile> profile = new MutableLiveData<>();
    private final MutableLiveData<Boolean> saveFailed = new MutableLiveData<>(false);
    private final AuthRepository auth = new AuthRepository();
    private final MutableLiveData<Boolean> signingOut = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> signedOut = new MutableLiveData<>(false);

    public SettingsViewModel() {
        load();
    }

    /** The signed-in user's profile. Guests (or no profile yet) get a guest profile with defaults. */
    public LiveData<UserProfile> getProfile() {
        return profile;
    }

    /** True after a save fails. Call {@link #onSaveErrorShown()} once the message is shown. */
    public LiveData<Boolean> getSaveFailed() {
        return saveFailed;
    }

    public void onSaveErrorShown() {
        saveFailed.setValue(false);
    }

    /** Saves new alert preferences. Does nothing for guests (saveSettings skips them anyway). */
    public void saveAlertPrefs(@NonNull AlertPrefs prefs) {
        UserProfile current = profile.getValue();
        if (current == null || current.isGuest()) return;

        current.setAlertPrefs(prefs);
        users.saveSettings(current, current.getSettings(), prefs)
                .addOnFailureListener(e -> saveFailed.setValue(true));
    }

    /**
     * Backs up language and text size for signed-in users (the Tips screen reads the language
     * from here). The phone already applied them, so guests and offline users lose nothing.
     */
    public void saveDisplaySettings(@NonNull String language, @NonNull String textSize) {
        UserProfile current = profile.getValue();
        if (current == null || current.isGuest()) return;

        UserSettings settings = current.getSettings() != null ? current.getSettings() : new UserSettings();
        settings.setLanguage(language);
        settings.setTextSize(textSize);
        current.setSettings(settings);
        users.saveSettings(current, settings, current.getAlertPrefs())
                .addOnFailureListener(e -> saveFailed.setValue(true));
    }

    /** True while sign-out is running. */
    public LiveData<Boolean> getSigningOut() {
        return signingOut;
    }

    /** True once sign-out has finished, so the screen can go to the sign-in page. */
    public LiveData<Boolean> getSignedOut() {
        return signedOut;
    }

    /**
     * Signs out. AuthRepository removes this phone's push token first, so the next person on
     * the phone doesn't get this user's alerts. Offline, it waits until it can reach Firestore.
     */
    public void signOut(@NonNull Context appContext) {
        if (Boolean.TRUE.equals(signingOut.getValue())) return;
        signingOut.setValue(true);
        auth.signOut(appContext).addOnCompleteListener(task -> signedOut.setValue(true));
    }

    private void load() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.isAnonymous()) {
            profile.setValue(guestProfile());
            return;
        }
        users.getProfile(user.getUid())
                .addOnSuccessListener(p -> profile.setValue(p != null ? p : guestProfile()))
                .addOnFailureListener(e -> profile.setValue(guestProfile()));
    }

    /** Default settings, locked, for guests or when the profile can't be loaded. */
    private static UserProfile guestProfile() {
        UserProfile p = new UserProfile();
        p.setGuest(true);
        return p;
    }
}
