package com.example.womensaftey1;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HomeFragment extends Fragment {
    private AppViewModel viewModel;
    private MaterialButton emergencyButton;
    private MaterialButton voiceMonitoringButton;
    private MaterialButton locationTrackingButton;
    private SwitchMaterial autoSOSSwitch;
    private SwitchMaterial safeZoneSwitch;
    private FloatingActionButton fabSettings;
    private TextView safetyStatusText;
    private MaterialCardView safetyStatusCard;
    private ValueAnimator pulseAnimator;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Initialize ViewModel on main thread
        viewModel = new ViewModelProvider(requireActivity()).get(AppViewModel.class);
        
        // Initialize views
        initializeViews(view);
        
        // Setup UI components on background thread
        executor.execute(() -> {
            setupEmergencyButton();
            setupVoiceMonitoring();
            setupLocationTracking();
            setupSwitches();
            setupSettingsButton();
            setupSafetyStatus();
        });
    }

    private void initializeViews(View view) {
        emergencyButton = view.findViewById(R.id.emergencyButton);
        voiceMonitoringButton = view.findViewById(R.id.voiceMonitoringButton);
        locationTrackingButton = view.findViewById(R.id.locationTrackingButton);
        autoSOSSwitch = view.findViewById(R.id.autoSOSSwitch);
        safeZoneSwitch = view.findViewById(R.id.safeZoneSwitch);
        fabSettings = view.findViewById(R.id.fabSettings);
        safetyStatusText = view.findViewById(R.id.safetyStatusText);
        safetyStatusCard = view.findViewById(R.id.safetyStatusCard);
    }

    private void setupEmergencyButton() {
        mainHandler.post(() -> {
            emergencyButton.setOnClickListener(v -> {
                viewModel.setEmergencyModeStatus(true);
                animateEmergencyButton();
                startEmergencyServices();
            });
        });
    }

    private void animateEmergencyButton() {
        if (pulseAnimator != null) {
            pulseAnimator.cancel();
        }

        pulseAnimator = ValueAnimator.ofFloat(1f, 1.1f, 1f);
        pulseAnimator.setDuration(1000);
        pulseAnimator.setRepeatCount(ValueAnimator.INFINITE);
        pulseAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        
        pulseAnimator.addUpdateListener(animation -> {
            float value = (float) animation.getAnimatedValue();
            emergencyButton.setScaleX(value);
            emergencyButton.setScaleY(value);
        });

        pulseAnimator.start();
    }

    private void setupVoiceMonitoring() {
        mainHandler.post(() -> {
            voiceMonitoringButton.setOnClickListener(v -> {
                boolean isActive = viewModel.getVoiceMonitoringStatus().getValue() != null && 
                                 viewModel.getVoiceMonitoringStatus().getValue();
                
                if (!isActive) {
                    startVoiceMonitoring();
                } else {
                    stopVoiceMonitoring();
                }
            });

            viewModel.getVoiceMonitoringStatus().observe(getViewLifecycleOwner(), this::updateVoiceMonitoringButton);
        });
    }

    private void updateVoiceMonitoringButton(boolean isActive) {
        if (isActive) {
            voiceMonitoringButton.setIconTintResource(R.color.primary);
            voiceMonitoringButton.setText("Voice Monitor Active");
        } else {
            voiceMonitoringButton.setIconTintResource(R.color.text_secondary);
            voiceMonitoringButton.setText("Voice Monitor");
        }
    }

    private void setupLocationTracking() {
        mainHandler.post(() -> {
            locationTrackingButton.setOnClickListener(v -> {
                boolean isActive = viewModel.getLocationTrackingStatus().getValue() != null && 
                                 viewModel.getLocationTrackingStatus().getValue();
                
                if (!isActive) {
                    startLocationTracking();
                } else {
                    stopLocationTracking();
                }
            });

            viewModel.getLocationTrackingStatus().observe(getViewLifecycleOwner(), this::updateLocationTrackingButton);
        });
    }

    private void updateLocationTrackingButton(boolean isActive) {
        if (isActive) {
            locationTrackingButton.setIconTintResource(R.color.primary);
            locationTrackingButton.setText("Location Active");
        } else {
            locationTrackingButton.setIconTintResource(R.color.text_secondary);
            locationTrackingButton.setText("Location");
        }
    }

    private void setupSwitches() {
        mainHandler.post(() -> {
            autoSOSSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    startShakeDetection();
                } else {
                    stopShakeDetection();
                }
            });

            safeZoneSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    startSafeZoneMonitoring();
                } else {
                    stopSafeZoneMonitoring();
                }
            });
        });
    }

    private void setupSettingsButton() {
        mainHandler.post(() -> {
            fabSettings.setOnClickListener(v -> openSettings());
        });
    }

    private void setupSafetyStatus() {
        mainHandler.post(() -> {
            viewModel.getEmergencyModeStatus().observe(getViewLifecycleOwner(), isEmergency -> {
                if (isEmergency) {
                    safetyStatusText.setText("EMERGENCY MODE ACTIVE");
                    safetyStatusCard.setCardBackgroundColor(getResources().getColor(R.color.emergency));
                    safetyStatusText.setTextColor(getResources().getColor(R.color.on_primary));
                } else {
                    safetyStatusText.setText("All systems active");
                    safetyStatusCard.setCardBackgroundColor(getResources().getColor(R.color.surface));
                    safetyStatusText.setTextColor(getResources().getColor(R.color.text_primary));
                }
            });
        });
    }

    private void startEmergencyServices() {
        executor.execute(() -> {
            startVoiceMonitoring();
            startLocationTracking();
            startEmergencyRecording();
        });
    }

    private void startVoiceMonitoring() {
        mainHandler.post(() -> {
            Intent serviceIntent = new Intent(requireContext(), VoiceRecognitionService.class);
            androidx.core.content.ContextCompat.startForegroundService(requireContext(), serviceIntent);
            viewModel.setVoiceMonitoringStatus(true);
        });
    }

    private void stopVoiceMonitoring() {
        mainHandler.post(() -> {
            Intent serviceIntent = new Intent(requireContext(), VoiceRecognitionService.class);
            requireContext().stopService(serviceIntent);
            viewModel.setVoiceMonitoringStatus(false);
        });
    }

    private void startLocationTracking() {
        mainHandler.post(() -> {
            Intent serviceIntent = new Intent(requireContext(), LocationService.class);
            requireContext().startForegroundService(serviceIntent);
            viewModel.setLocationTrackingStatus(true);
        });
    }

    private void stopLocationTracking() {
        mainHandler.post(() -> {
            Intent serviceIntent = new Intent(requireContext(), LocationService.class);
            requireContext().stopService(serviceIntent);
            viewModel.setLocationTrackingStatus(false);
        });
    }

    private void startShakeDetection() {
        // Implement shake detection
    }

    private void stopShakeDetection() {
        // Stop shake detection
    }

    private void startSafeZoneMonitoring() {
        // Implement safe zone monitoring
    }

    private void stopSafeZoneMonitoring() {
        // Stop safe zone monitoring
    }

    private void startEmergencyRecording() {
        mainHandler.post(() -> {
            Intent serviceIntent = new Intent(requireContext(), EmergencyRecordingService.class);
            requireContext().startForegroundService(serviceIntent);
        });
    }

    private void openSettings() {
        mainHandler.post(() -> {
            SettingsFragment settingsFragment = new SettingsFragment();
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, settingsFragment)
                    .addToBackStack(null)
                    .commit();
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (pulseAnimator != null) {
            pulseAnimator.cancel();
        }
        executor.shutdown();
    }
}
