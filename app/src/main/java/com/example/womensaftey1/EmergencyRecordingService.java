package com.example.womensaftey1;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EmergencyRecordingService extends Service {

    private static final String TAG = "EmergencyRecordingSvc";
    private static final String CHANNEL_ID = "emergency_recording_channel";
    private static final int NOTIFICATION_ID = 3;

    private MediaRecorder mediaRecorder;
    private ExecutorService executorService;
    private String currentRecordingPath;
    private boolean isRecording = false;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        executorService = Executors.newSingleThreadExecutor();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        startForeground(NOTIFICATION_ID, createNotification());
        startRecording();
        return START_STICKY;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Emergency Recording",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Channel for emergency audio recording");
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private Notification createNotification() {
        Intent intent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent, PendingIntent.FLAG_IMMUTABLE
        );

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Emergency Recording Active")
                .setContentText("Recording emergency audio")
                .setSmallIcon(R.drawable.ic_mic)
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setOngoing(true)
                .build();
    }

    private void startRecording() {
        if (isRecording) return;

        executorService.execute(() -> {
            try {
                // Setup MediaRecorder
                mediaRecorder = new MediaRecorder();
                mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
                mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
                mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
                mediaRecorder.setAudioSamplingRate(44100);
                mediaRecorder.setAudioEncodingBitRate(128000);

                // Create output directory
                File directory = new File(getExternalFilesDir(null), "EmergencyRecordings");
                if (!directory.exists()) directory.mkdirs();

                // Generate filename
                String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
                currentRecordingPath = new File(directory, "emergency_" + timestamp + ".mp4").getAbsolutePath();

                mediaRecorder.setOutputFile(currentRecordingPath);
                mediaRecorder.prepare();
                mediaRecorder.start();
                isRecording = true;

                Log.d(TAG, "Recording started: " + currentRecordingPath);

                // Record for 5 minutes
                Thread.sleep(5 * 60 * 1000); // 5 min
                stopRecording();

            } catch (IOException | InterruptedException e) {
                Log.e(TAG, "Recording failed", e);
                stopRecording();
            }
        });
    }

    private void stopRecording() {
        if (!isRecording || mediaRecorder == null) return;

        try {
            mediaRecorder.stop();
            mediaRecorder.release();
            mediaRecorder = null;
            isRecording = false;

            Log.d(TAG, "Recording stopped: " + currentRecordingPath);

            // Proceed to upload
            uploadRecording();

        } catch (Exception e) {
            Log.e(TAG, "Failed to stop recording", e);
        }
    }

    private void uploadRecording() {
        if (currentRecordingPath == null) return;

        // Get token and userId from shared preferences
        String token = getSharedPreferences("user_prefs", MODE_PRIVATE).getString("token", null);
        String userId = getSharedPreferences("user_prefs", MODE_PRIVATE).getString("userId", null);

        if (token == null || userId == null) {
            Log.e(TAG, "Missing auth token or userId");
            return;
        }

        File file = new File(currentRecordingPath);
        if (!file.exists()) {
            Log.e(TAG, "Recording file not found: " + currentRecordingPath);
            return;
        }

        BackendConnection backend = new BackendConnection(this);
        backend.uploadEmergencyRecording(userId, token, currentRecordingPath, new BackendConnection.ResponseCallback() {
            @Override
            public void onSuccess(JSONObject response) {
                Log.d(TAG, "Recording uploaded successfully ✅");
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Upload failed ❌: " + error);
            }
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        stopRecording();
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
