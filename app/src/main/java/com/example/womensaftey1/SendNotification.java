package com.example.womensaftey1;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.telephony.SmsManager;
import android.util.Log;

import androidx.core.content.ContextCompat;

import java.util.List;

public class SendNotification {

    public static void sendSMS(Context context, List<EmergencyContact> contacts, String locationUrl) {
        if (contacts == null || contacts.isEmpty()) {
            Log.w("SendNotification", "No emergency contacts found.");
            return;
        }

        if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            Log.e("SendNotification", "SMS permission not granted");
            return;
        }

        String message = "⚠️ Emergency Alert!\nThe user has triggered emergency services. Track their location here: " + locationUrl;

        SmsManager smsManager = SmsManager.getDefault();
        for (EmergencyContact emergencycontact : contacts) {
            String contact = emergencycontact.getPhone();
            try {
                smsManager.sendTextMessage(contact, null, message, null, null);
                Log.i("SendNotification", "SMS sent to " + contact);
            } catch (Exception e) {
                Log.e("SendNotification", "Failed to send SMS to " + contact + ": " + e.getMessage());
            }
        }
    }
}
