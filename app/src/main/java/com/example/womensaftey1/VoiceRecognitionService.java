package com.example.womensaftey1;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.util.Log;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class VoiceRecognitionService extends Service {
    private static final String TAG = "VoiceRecognitionService";
    private static final int NOTIFICATION_ID = 1;
    private static final String CHANNEL_ID = "voice_recognition_channel";
    private SpeechRecognizer speechRecognizer;
    private Intent recognizerIntent;
    private boolean isListening = false;
    private static final List<String> SOS_COMMANDS = Arrays.asList(
            "help me",
            "sos",
            "emergency",
            "save me",
            "i'm in danger",
            "i need help",
            "help",
            "danger",
            "save",
            "rescue",
            "i'm not safe",
            "i'm unsafe",
            "i'm in trouble",
            "i need assistance",
            "i need rescue",
            "i need saving",
            "i need help immediately",
            "i'm in an emergency",
            "i'm in a dangerous situation",
            "i'm being threatened"
    );

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // Start foreground with notification
        startForegroundServiceWithNotification();
        
        // Start voice recognition logic
        startVoiceRecognition();
        
        return START_STICKY;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Voice Recognition Service",
                NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Voice recognition service for safety monitoring");
            
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    private void startForegroundServiceWithNotification() {
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Voice Recognition Active")
                .setContentText("Monitoring for emergency keywords")
                .setSmallIcon(R.drawable.ic_mic)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_SERVICE)
                .build();

        startForeground(NOTIFICATION_ID, notification);
    }

    private void startVoiceRecognition() {
        setupSpeechRecognizer();
    }

    private void setupSpeechRecognizer() {
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
        recognizerIntent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        recognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        recognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        recognizerIntent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
        recognizerIntent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);

        speechRecognizer.setRecognitionListener(new RecognitionListener() {
            @Override
            public void onReadyForSpeech(Bundle params) {
                isListening = true;
                Log.d(TAG, "Ready for speech");
            }

            @Override
            public void onBeginningOfSpeech() {
                Log.d(TAG, "Speech started");
            }

            @Override
            public void onRmsChanged(float rmsdB) {
                // Optional: Implement if needed
            }

            @Override
            public void onBufferReceived(byte[] buffer) {
                // Optional: Implement if needed
            }

            @Override
            public void onEndOfSpeech() {
                isListening = false;
                Log.d(TAG, "Speech ended");
            }

            @Override
            public void onError(int error) {
                isListening = false;
                Log.e(TAG, "Recognition error: " + error);
                restartListening();
            }

            @Override
            public void onResults(Bundle results) {
                ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (matches != null && !matches.isEmpty()) {
                    String recognizedText = matches.get(0).toLowerCase();
                    Log.d(TAG, "Recognized: " + recognizedText);
                    checkForSOSCommand(recognizedText);
                }
                restartListening();
            }

            @Override
            public void onPartialResults(Bundle partialResults) {
                ArrayList<String> matches = partialResults.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (matches != null && !matches.isEmpty()) {
                    String partialText = matches.get(0).toLowerCase();
                    Log.d(TAG, "Partial: " + partialText);
                    checkForSOSCommand(partialText);
                }
            }

            @Override
            public void onEvent(int eventType, Bundle params) {
                // Optional: Implement if needed
            }
        });

        startListening();
    }

    private void checkForSOSCommand(String text) {
        for (String command : SOS_COMMANDS) {
            if (text.contains(command)) {
                showSOSNotification();
                // Trigger emergency actions
                triggerEmergencyActions();
                break;
            }
        }
    }

    private void showSOSNotification() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent, PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_warning)
                .setContentTitle("EMERGENCY ALERT")
                .setContentText("SOS command detected! Help is on the way.")
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setVibrate(new long[]{0, 1000, 500, 1000})
                .setLights(0xFF0000, 1000, 1000);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            builder.setChannelId(CHANNEL_ID);
        }

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) 
                == PackageManager.PERMISSION_GRANTED) {
            notificationManager.notify(2, builder.build());
        }
    }

    private void triggerEmergencyActions() {
        // Start emergency recording service
        Intent recordIntent = new Intent(this, EmergencyRecordingService.class);
        startService(recordIntent);

        // Send location updates
        Intent locationIntent = new Intent(this, LocationService.class);
        startService(locationIntent);

        // TODO: Add more emergency actions as needed
    }

    private void startListening() {
        if (!isListening) {
            speechRecognizer.startListening(recognizerIntent);
        }
    }

    private void restartListening() {
        if (!isListening) {
            new Handler().postDelayed(this::startListening, 1000);
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (speechRecognizer != null) {
            speechRecognizer.destroy();
        }
        Log.d(TAG, "Voice recognition service destroyed");
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
