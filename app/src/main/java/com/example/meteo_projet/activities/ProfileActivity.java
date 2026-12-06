package com.example.meteo_projet.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.meteo_projet.R;
import com.example.meteo_projet.data.PreferencesManager;

public class ProfileActivity extends AppCompatActivity {

    private PreferencesManager preferencesManager;

    private EditText etProfileLastName;
    private EditText etProfileFirstName;
    private EditText etProfileState;
    private EditText etProfileCity;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        preferencesManager = new PreferencesManager(this);

        initViews();
        loadProfileData();
    }

    private void initViews() {
        ImageView btnHeaderBack = findViewById(R.id.btnHeaderBack);
        btnHeaderBack.setOnClickListener(v -> finish());

        etProfileLastName = findViewById(R.id.etProfileLastName);
        etProfileFirstName = findViewById(R.id.etProfileFirstName);
        etProfileState = findViewById(R.id.etProfileState);
        etProfileCity = findViewById(R.id.etProfileCity);

        View btnSaveProfile = findViewById(R.id.btnSaveProfile);
        btnSaveProfile.setOnClickListener(v -> saveProfileData());

        View btnNotificationSettings = findViewById(R.id.btnNotificationSettings);
        btnNotificationSettings.setOnClickListener(v -> showNotificationSettingsDialog());
    }

    private void loadProfileData() {
        etProfileLastName.setText(preferencesManager.getUserLastName());
        etProfileFirstName.setText(preferencesManager.getUserFirstName());
        etProfileState.setText(preferencesManager.getUserState());
        etProfileCity.setText(preferencesManager.getUserCity());
    }

    private void saveProfileData() {
        String lastName = etProfileLastName.getText().toString().trim();
        String firstName = etProfileFirstName.getText().toString().trim();
        String state = etProfileState.getText().toString().trim();
        String city = etProfileCity.getText().toString().trim();

        preferencesManager.saveUserProfile(lastName, firstName, state, city);
        Toast.makeText(this, R.string.profile_saved_success, Toast.LENGTH_SHORT).show();
    }

    private void showNotificationSettingsDialog() {
        boolean currentSetting = preferencesManager.areNotificationsEnabled();
        String[] options = {"Notifications activées (Alertes Sévères & Extrêmes)"};
        boolean[] checkedItems = {currentSetting};

        new AlertDialog.Builder(this)
                .setTitle(R.string.profile_notification_settings)
                .setMultiChoiceItems(options, checkedItems, (dialog, which, isChecked) -> preferencesManager.setNotificationsEnabled(isChecked))
                .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                .show();
    }
}