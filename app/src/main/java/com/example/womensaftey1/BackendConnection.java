package com.example.womensaftey1;

import android.content.Context;
import android.util.Log;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class BackendConnection {
    private static final String TAG = "BackendConnection";
    private static final String BASE_URL = "http://your-backend-url/api/"; // <- Replace this
    private final RequestQueue requestQueue;
    private final Context context;

    public BackendConnection(Context context) {
        this.context = context;
        this.requestQueue = Volley.newRequestQueue(context);
    }

    public interface BackendCallback {
        void onSuccess(JSONObject response);
        void onError(String error);
    }

    public interface ResponseCallback {
        void onSuccess(JSONObject response);
        void onError(String error);
    }

    public void uploadEmergencyRecording(String userId, String token, String filePath, ResponseCallback callback) {
        String url = BASE_URL + "emergency/upload_recording/";

        File file = new File(filePath);
        if (!file.exists()) {
            callback.onError("Recording file does not exist.");
            return;
        }

        VolleyMultipartRequest multipartRequest = new VolleyMultipartRequest(
                Request.Method.POST,
                url,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(new String(response.data));
                        callback.onSuccess(obj);
                    } catch (JSONException e) {
                        callback.onError("Invalid server response");
                    }
                },
                error -> {
                    String msg = (error.getMessage() != null) ? error.getMessage() : "Upload failed";
                    callback.onError(msg);
                }
        ) {
            @Override
            protected Map<String, DataPart> getByteData() {
                Map<String, DataPart> params = new HashMap<>();
                params.put("recording", new DataPart(file.getName(), Utils.getFileData(file), "audio/mp4"));
                return params;
            }

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                headers.put("user_id", userId);
                return headers;
            }
        };

        requestQueue.add(multipartRequest);
    }

    public void sendLocation(Map<String, String> locationParams, BackendCallback callback) {
        String url = BASE_URL + "location/update/";
        
        // Get user credentials from SharedPreferences
        String token = context.getSharedPreferences("user_prefs", 0)
                .getString("token", null);
        String userId = context.getSharedPreferences("user_prefs", 0)
                .getString("userId", null);

        if (token == null || userId == null) {
            callback.onError("User not authenticated");
            return;
        }

        // Add user ID to params
        locationParams.put("user_id", userId);

        // Create JSON request body
        JSONObject jsonBody = new JSONObject(locationParams);

        // Create request
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                jsonBody,
                response -> callback.onSuccess(response),
                error -> {
                    String errorMsg = error.getMessage() != null ? error.getMessage() : "Failed to update location";
                    callback.onError(errorMsg);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };

        requestQueue.add(request);
    }

    public void getEmergencyContacts(String userId, String token, BackendCallback callback) {
        String url = BASE_URL + "emergency-contacts/";

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> callback.onSuccess(response),
                error -> {
                    String errorMsg = error.getMessage() != null ? error.getMessage() : "Failed to fetch contacts";
                    callback.onError(errorMsg);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                headers.put("user_id", userId);
                return headers;
            }
        };

        requestQueue.add(request);
    }

    public void addEmergencyContact(String userId, String token, EmergencyContact contact, BackendCallback callback) {
        String url = BASE_URL + "emergency-contacts/add/";

        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("name", contact.getName());
            jsonBody.put("phone", contact.getPhone());
            jsonBody.put("relationship", contact.getRelationship());

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST,
                    url,
                    jsonBody,
                    response -> callback.onSuccess(response),
                    error -> {
                        String errorMsg = error.getMessage() != null ? error.getMessage() : "Failed to add contact";
                        callback.onError(errorMsg);
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Authorization", "Bearer " + token);
                    headers.put("user_id", userId);
                    headers.put("Content-Type", "application/json");
                    return headers;
                }
            };

            requestQueue.add(request);
        } catch (JSONException e) {
            callback.onError("Error creating contact data");
        }
    }

    public void deleteEmergencyContact(String userId, String token, String contactId, BackendCallback callback) {
        String url = BASE_URL + "emergency-contacts/delete/" + contactId + "/";

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.DELETE,
                url,
                null,
                response -> callback.onSuccess(response),
                error -> {
                    String errorMsg = error.getMessage() != null ? error.getMessage() : "Failed to delete contact";
                    callback.onError(errorMsg);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                headers.put("user_id", userId);
                return headers;
            }
        };

        requestQueue.add(request);
    }

    public void getProfile(String token, BackendCallback callback) {
        String url = BASE_URL + "profile/";

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> callback.onSuccess(response),
                error -> {
                    String errorMsg = error.getMessage() != null ? error.getMessage() : "Failed to fetch profile";
                    callback.onError(errorMsg);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                return headers;
            }
        };

        requestQueue.add(request);
    }

    public void updateProfile(String token, String name, String phone, String emergencyContact, BackendCallback callback) {
        String url = BASE_URL + "profile/update/";

        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("name", name);
            jsonBody.put("phone", phone);
            jsonBody.put("emergency_contact", emergencyContact);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.PUT,
                    url,
                    jsonBody,
                    response -> callback.onSuccess(response),
                    error -> {
                        String errorMsg = error.getMessage() != null ? error.getMessage() : "Failed to update profile";
                        callback.onError(errorMsg);
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Authorization", "Bearer " + token);
                    headers.put("Content-Type", "application/json");
                    return headers;
                }
            };

            requestQueue.add(request);
        } catch (JSONException e) {
            callback.onError("Error creating profile data");
        }
    }

    public void getSettings(String token, BackendCallback callback) {
        String url = BASE_URL + "settings/";

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> callback.onSuccess(response),
                error -> {
                    String errorMsg = error.getMessage() != null ? error.getMessage() : "Failed to fetch settings";
                    callback.onError(errorMsg);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                return headers;
            }
        };

        requestQueue.add(request);
    }

    public void updateSettings(String token, 
                             boolean safeZoneEnabled,
                             boolean locationTrackingEnabled,
                             boolean voiceMonitoringEnabled,
                             boolean notificationsEnabled,
                             boolean soundEnabled,
                             boolean vibrationEnabled,
                             boolean locationEnabled,
                             boolean backgroundLocationEnabled,
                             boolean autoSOSEnabled,
                             boolean shareLocationEnabled,
                             BackendCallback callback) {
        String url = BASE_URL + "settings/update/";

        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("safe_zone_enabled", safeZoneEnabled);
            jsonBody.put("location_tracking_enabled", locationTrackingEnabled);
            jsonBody.put("voice_monitoring_enabled", voiceMonitoringEnabled);
            jsonBody.put("notifications_enabled", notificationsEnabled);
            jsonBody.put("sound_enabled", soundEnabled);
            jsonBody.put("vibration_enabled", vibrationEnabled);
            jsonBody.put("location_enabled", locationEnabled);
            jsonBody.put("background_location_enabled", backgroundLocationEnabled);
            jsonBody.put("auto_sos_enabled", autoSOSEnabled);
            jsonBody.put("share_location_enabled", shareLocationEnabled);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.PUT,
                    url,
                    jsonBody,
                    response -> callback.onSuccess(response),
                    error -> {
                        String errorMsg = error.getMessage() != null ? error.getMessage() : "Failed to update settings";
                        callback.onError(errorMsg);
                    }
            ) {
                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Authorization", "Bearer " + token);
                    headers.put("Content-Type", "application/json");
                    return headers;
                }
            };

            requestQueue.add(request);
        } catch (JSONException e) {
            callback.onError("Error creating settings data");
        }
    }
}
