package com.example.womensaftey1;

import android.Manifest;
import android.app.IntentService;
import android.content.Intent;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.telephony.SmsManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresPermission;
import androidx.core.app.ActivityCompat;
import androidx.core.app.JobIntentService;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;
import java.util.ArrayList;

/**
 * Background service that fetches the device location and sends an SMS to stored emergency contacts.
 */
public class Notification extends JobIntentService {
    public static final String EXTRA_CONTACTS = "contacts_list";
    private FusedLocationProviderClient fusedLocationClient;

    public static void enqueueWork(Context context, Intent work) {
        enqueueWork(context, Notification.class, 1000, work);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
    }

    @RequiresPermission(allOf = {Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION})
    @Override
    protected void onHandleWork(@NonNull Intent intent) {
        ArrayList<String> contacts = intent.getStringArrayListExtra(EXTRA_CONTACTS);
        if (contacts == null || contacts.isEmpty()) return;

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    String message;
                    if (location != null) {
                        double lat = location.getLatitude();
                        double lon = location.getLongitude();
                        message = "Emergency! My location: https://maps.google.com/?q=" + lat + "," + lon;
                    } else {
                        message = "Emergency! Unable to get location.";
                    }

                    SmsManager smsManager = SmsManager.getDefault();
                    for (String number : contacts) {
                        smsManager.sendTextMessage(number, null, message, null, null);
                    }
                });
    }
}

