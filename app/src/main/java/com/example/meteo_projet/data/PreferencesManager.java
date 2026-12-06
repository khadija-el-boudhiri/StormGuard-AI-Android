package com.example.meteo_projet.data;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

public class PreferencesManager {
    private static final String PREF_NAME = "stormguard_prefs";
    private static final String KEY_READ_ALERTS = "key_read_alerts";
    private static final String KEY_USER_LAST_NAME = "key_last_name";
    private static final String KEY_USER_FIRST_NAME = "key_first_name";
    private static final String KEY_USER_STATE = "key_state";
    private static final String KEY_USER_CITY = "key_city";
    private static final String KEY_NOTIFICATIONS_ENABLED = "key_notif_enabled";

    private final SharedPreferences prefs;

    public PreferencesManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void markAlertAsRead(String alertId) {
        Set<String> readSet = new HashSet<>(getReadAlertIds());
        readSet.add(alertId);
        prefs.edit().putStringSet(KEY_READ_ALERTS, readSet).apply();
    }

    public boolean isAlertRead(String alertId) {
        return getReadAlertIds().contains(alertId);
    }

    public Set<String> getReadAlertIds() {
        return prefs.getStringSet(KEY_READ_ALERTS, new HashSet<>());
    }

    public void saveUserProfile(String lastName, String firstName, String state, String city) {
        prefs.edit()
                .putString(KEY_USER_LAST_NAME, lastName)
                .putString(KEY_USER_FIRST_NAME, firstName)
                .putString(KEY_USER_STATE, state)
                .putString(KEY_USER_CITY, city)
                .apply();
    }

    public String getUserLastName() {
        return prefs.getString(KEY_USER_LAST_NAME, "Moujib");
    }

    public String getUserFirstName() {
        return prefs.getString(KEY_USER_FIRST_NAME, "Fatima Ezzahra");
    }

    public String getUserState() {
        return prefs.getString(KEY_USER_STATE, "New York");
    }

    public String getUserCity() {
        return prefs.getString(KEY_USER_CITY, "Brooklyn");
    }

    public void setNotificationsEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled).apply();
    }

    public boolean areNotificationsEnabled() {
        return prefs.getBoolean(KEY_NOTIFICATIONS_ENABLED, true);
    }
}