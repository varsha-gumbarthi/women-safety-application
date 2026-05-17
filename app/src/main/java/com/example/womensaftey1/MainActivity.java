package com.example.womensaftey1;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.navigation.NavigationView;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private static final int REQUEST_PERMISSIONS_CODE = 1001;
    private RecyclerView recyclerView;
    private EmergencyContactsAdapter adapter;
    private List<EmergencyContact> savedContactsList;
    private AppViewModel viewModel;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private TextView navHeaderName;
    private TextView navHeaderEmail;

    // Modern permission launcher
    private final ActivityResultLauncher<String[]> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), this::handlePermissionsResult);

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        hasAllPermissions();
        initToolbarAndDrawer();
        initViewModel();
        createNotificationChannels();
        setupErrorObserver();

        // 1) Bind RecyclerView

        // 2) Load your saved contacts

        // 3) Set up adapter

        // 4) Permission check & start service
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.SEND_SMS, Manifest.permission.ACCESS_FINE_LOCATION},
                    REQUEST_PERMISSIONS_CODE);

        } else {
            startNotification();
        }


        new Handler(Looper.getMainLooper()).post(() -> {
            if (checkPermissions()) {
                startServicesWithStagger();
            } else {
                requestPermissions();
            }

            if (savedInstanceState == null) {
                loadFragment(new HomeFragment());
            }
        });
    }

    private void startNotification() {
        ArrayList<String> contacts = new ArrayList<>();
        contacts.add("9177210515");
        contacts.add("9381301429");
        Intent intent = new Intent(this, Notification.class);
        intent.putStringArrayListExtra(Notification.EXTRA_CONTACTS, contacts);
        Notification.enqueueWork(this, intent);
    }
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        if (requestCode == REQUEST_PERMISSIONS_CODE) {
            // If both permissions were granted, start the service
            if (grantResults.length == 2
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED
                    && grantResults[1] == PackageManager.PERMISSION_GRANTED) {

                startNotification();
            }
        } else {
            super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        }
    }
    private void initToolbarAndDrawer() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);

        // Setup navigation drawer
        setupNavigationDrawer();
    }

    private void initViewModel() {
        viewModel = new ViewModelProvider(this).get(AppViewModel.class);
    }

    private void setupErrorObserver() {
        viewModel.getErrorLiveData().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Snackbar.make(findViewById(android.R.id.content), error, Snackbar.LENGTH_LONG)
                        .setAction("Dismiss", v -> {})
                        .show();
            }
        });
    }

    private void handlePermissionsResult(Map<String, Boolean> result) {
        if (areAllPermissionsGranted(result)) {
            Log.d("Permissions", "✅ All permissions granted");
            startServicesWithStagger();
        } else {
            showError("❗ Required permissions were denied. Some features may not work properly.");
        }
    }

    private boolean checkPermissions() {
        for (String permission : getRequiredPermissions()) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    private void requestPermissions() {
        permissionLauncher.launch(getRequiredPermissions());
    }

    private boolean areAllPermissionsGranted(@NonNull Map<String, Boolean> result) {
        for (Boolean granted : result.values()) {
            if (!granted) return false;
        }
        return true;
    }

    private void startServicesWithStagger() {
        Handler handler = new Handler(Looper.getMainLooper());
        handler.postDelayed(this::startVoiceService, 200);
        handler.postDelayed(this::startLocationService, 500);
        handler.postDelayed(this::startEmergencyRecordingService, 800);
    }

    private void startVoiceService() {
        try {
        Intent serviceIntent = new Intent(this, VoiceRecognitionService.class);
        ContextCompat.startForegroundService(this, serviceIntent);
            Log.d("ServiceStart", "🎙️ VoiceRecognitionService started");
        } catch (Exception e) {
            viewModel.setError("Failed to start Voice service: " + e.getMessage());
        }
    }

    private void startLocationService() {
        try {
            Intent locationIntent = new Intent(this, LocationService.class);
            ContextCompat.startForegroundService(this, locationIntent);
            Log.d("ServiceStart", "📍 LocationService started");
        } catch (Exception e) {
            viewModel.setError("Failed to start Location service: " + e.getMessage());
        }
    }

    private void startEmergencyRecordingService() {
        try {
            Intent recordIntent = new Intent(this, EmergencyRecordingService.class);
            ContextCompat.startForegroundService(this, recordIntent);
            Log.d("ServiceStart", "🎧 EmergencyRecordingService started");
        } catch (Exception e) {
            viewModel.setError("Failed to start Recording service: " + e.getMessage());
        }
    }

    private void createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager == null) return;

            NotificationChannel voiceChannel = new NotificationChannel(
                    "voice_channel", "Voice Recognition", NotificationManager.IMPORTANCE_LOW);
            voiceChannel.setDescription("Channel for continuous voice recognition");

            NotificationChannel locationChannel = new NotificationChannel(
                    "location_channel", "Location Updates", NotificationManager.IMPORTANCE_LOW);
            locationChannel.setDescription("Channel for location tracking");

            NotificationChannel recordingChannel = new NotificationChannel(
                    "emergency_recording_channel", "Emergency Audio", NotificationManager.IMPORTANCE_LOW);
            recordingChannel.setDescription("Channel for emergency recording");

            manager.createNotificationChannel(voiceChannel);
            manager.createNotificationChannel(locationChannel);
            manager.createNotificationChannel(recordingChannel);
        }
    }

    private void setupNavigationDrawer() {
        // Setup drawer toggle
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Enable the home button
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setHomeButtonEnabled(true);

        // Setup navigation view
        navigationView.setNavigationItemSelectedListener(this);

        // Setup header views
        View headerView = navigationView.getHeaderView(0);
        navHeaderName = headerView.findViewById(R.id.nav_header_name);
        navHeaderEmail = headerView.findViewById(R.id.nav_header_email);

        // Update header with user info
        updateNavHeader();
    }

    private void updateNavHeader() {
        // TODO: Update with actual user data from SharedPreferences or backend
        navHeaderName.setText("User Name");
        navHeaderEmail.setText("user@example.com");
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_home) {
            loadFragment(new HomeFragment());
        } else if (id == R.id.nav_profile) {
            loadFragment(new ProfileFragment());
        } else if (id == R.id.nav_emergency_contacts) {
            loadFragment(new EmergencyContactsFragment());
        } else if (id == R.id.nav_settings) {
            loadFragment(new SettingsFragment());
        } else if (id == R.id.nav_logout) {
            // Handle logout
            handleLogout();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void loadFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        transaction.commit();
    }

    private void handleLogout() {
        // TODO: Implement logout logic
        Snackbar.make(drawerLayout, "Logout successful", Snackbar.LENGTH_SHORT).show();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                drawerLayout.closeDrawer(GravityCompat.START);
            } else {
                drawerLayout.openDrawer(GravityCompat.START);
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private boolean hasAllPermissions() {
        for (String permission : getRequiredPermissions()) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    private String[] getRequiredPermissions() {
        List<String> permissions = new ArrayList<>();
        permissions.add(Manifest.permission.RECORD_AUDIO);
        permissions.add(Manifest.permission.ACCESS_FINE_LOCATION);
        permissions.add(Manifest.permission.ACCESS_COARSE_LOCATION);
        permissions.add(Manifest.permission.FOREGROUND_SERVICE);
        permissions.add(Manifest.permission.FOREGROUND_SERVICE_MICROPHONE);
        permissions.add(Manifest.permission.FOREGROUND_SERVICE_LOCATION);
        permissions.add(Manifest.permission.SEND_SMS); // ← Don't forget this if you're sending messages
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS);
        }
        return permissions.toArray(new String[0]);
    }

    private void showError(String message) {
        Snackbar.make(findViewById(android.R.id.content), message, Snackbar.LENGTH_LONG)
                .setAction("Dismiss", v -> {})
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (viewModel != null) {
            viewModel.setError(null); // cleanup errors
        }
        Log.d("MainActivity", "🔥 onDestroy called — cleaning up");
    }
}
