package com.example.womensaftey1;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.button.MaterialButton;

import org.json.JSONException;
import org.json.JSONObject;

public class SettingsFragment extends Fragment {
    private SwitchMaterial safeZoneSwitch;
    private SwitchMaterial locationTrackingSwitch;
    private SwitchMaterial voiceMonitoringSwitch;
    private SwitchMaterial notificationSwitch;
    private SwitchMaterial soundSwitch;
    private SwitchMaterial vibrationSwitch;
    private SwitchMaterial locationSwitch;
    private SwitchMaterial backgroundLocationSwitch;
    private SwitchMaterial autoSOSSwitch;
    private SwitchMaterial shareLocationSwitch;
    private MaterialButton updateSettingsButton;
    private BackendConnection backendConnection;
    private SharedPreferences sharedPreferences;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        // Initialize views
        safeZoneSwitch = view.findViewById(R.id.safeZoneSwitch);
        locationTrackingSwitch = view.findViewById(R.id.locationTrackingSwitch);
        voiceMonitoringSwitch = view.findViewById(R.id.voiceMonitoringSwitch);
        notificationSwitch = view.findViewById(R.id.notificationSwitch);
        soundSwitch = view.findViewById(R.id.soundSwitch);
        vibrationSwitch = view.findViewById(R.id.vibrationSwitch);
        locationSwitch = view.findViewById(R.id.locationSwitch);
        backgroundLocationSwitch = view.findViewById(R.id.backgroundLocationSwitch);
        autoSOSSwitch = view.findViewById(R.id.autoSOSSwitch);
        shareLocationSwitch = view.findViewById(R.id.shareLocationSwitch);
        updateSettingsButton = view.findViewById(R.id.updateSettings);

        // Initialize BackendConnection
        backendConnection = new BackendConnection(requireContext());
        sharedPreferences = requireContext().getSharedPreferences("user_prefs", 0);

        // Load current settings
        loadSettings();

        // Set up update button click listener
        updateSettingsButton.setOnClickListener(v -> updateSettings());

        return view;
    }

    private void loadSettings() {
        String token = sharedPreferences.getString("token", "");
        if (token.isEmpty()) {
            Toast.makeText(requireContext(), "Please login first", Toast.LENGTH_SHORT).show();
            return;
        }

        backendConnection.getSettings(token, new BackendConnection.BackendCallback() {
            @Override
            public void onSuccess(JSONObject response) {
                try {
                    // Update UI with current settings
                    safeZoneSwitch.setChecked(response.getBoolean("safe_zone_enabled"));
                    locationTrackingSwitch.setChecked(response.getBoolean("location_tracking_enabled"));
                    voiceMonitoringSwitch.setChecked(response.getBoolean("voice_monitoring_enabled"));
                    notificationSwitch.setChecked(response.getBoolean("notifications_enabled"));
                    soundSwitch.setChecked(response.getBoolean("sound_enabled"));
                    vibrationSwitch.setChecked(response.getBoolean("vibration_enabled"));
                    locationSwitch.setChecked(response.getBoolean("location_enabled"));
                    backgroundLocationSwitch.setChecked(response.getBoolean("background_location_enabled"));
                    autoSOSSwitch.setChecked(response.getBoolean("auto_sos_enabled"));
                    shareLocationSwitch.setChecked(response.getBoolean("share_location_enabled"));
                } catch (JSONException e) {
                    Toast.makeText(requireContext(), "Error loading settings", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String error) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateSettings() {
        String token = sharedPreferences.getString("token", "");
        if (token.isEmpty()) {
            Toast.makeText(requireContext(), "Please login first", Toast.LENGTH_SHORT).show();
            return;
        }

        backendConnection.updateSettings(
            token,
            safeZoneSwitch.isChecked(),
            locationTrackingSwitch.isChecked(),
            voiceMonitoringSwitch.isChecked(),
            notificationSwitch.isChecked(),
            soundSwitch.isChecked(),
            vibrationSwitch.isChecked(),
            locationSwitch.isChecked(),
            backgroundLocationSwitch.isChecked(),
            autoSOSSwitch.isChecked(),
            shareLocationSwitch.isChecked(),
            new BackendConnection.BackendCallback() {
                @Override
                public void onSuccess(JSONObject response) {
                    Toast.makeText(requireContext(), "Settings updated successfully", Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
                }
            }
        );
    }
} 