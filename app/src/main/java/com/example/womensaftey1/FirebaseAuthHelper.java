package com.example.womensaftey1;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class FirebaseAuthHelper {
    private static final String TAG = "FirebaseAuthHelper";
    private static final int RC_SIGN_IN = 9001;
    private static final String WEB_CLIENT_ID = "191619484824-urja138mt059ktvo0s7psqdff23lq2c5.apps.googleusercontent.com";

    private final Context context;
    private final FirebaseAuth mAuth;
    private final GoogleSignInClient mGoogleSignInClient;
    private final FirebaseFirestore db;

    public interface AuthCallback {
        void onSuccess(FirebaseUser user);
        void onError(String error);
    }

    public FirebaseAuthHelper(Context context) {
        this.context = context;
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Configure Google Sign In with the correct web client ID
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(WEB_CLIENT_ID)
                .requestEmail()
                .build();

        mGoogleSignInClient = GoogleSignIn.getClient(context, gso);
        Log.d(TAG, "FirebaseAuthHelper initialized with web client ID: " + WEB_CLIENT_ID);
    }

    public Intent getSignInIntent() {
        return mGoogleSignInClient.getSignInIntent();
    }

    public void handleSignInResult(Intent data, AuthCallback callback) {
        Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
        try {
            GoogleSignInAccount account = task.getResult(ApiException.class);
            Log.d(TAG, "Google Sign In successful: " + account.getEmail());
            firebaseAuthWithGoogle(account.getIdToken(), callback);
        } catch (ApiException e) {
            Log.w(TAG, "Google sign in failed", e);
            Log.e(TAG, "Sign in failed with status code: " + e.getStatusCode());
            Log.e(TAG, "Sign in failed with message: " + e.getMessage());
            callback.onError("Google sign in failed: " + e.getMessage());
        }
    }

    private void firebaseAuthWithGoogle(String idToken, AuthCallback callback) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            Log.d(TAG, "Firebase auth successful: " + user.getEmail());
                            updateUserProfile(user, callback);
                        } else {
                            Log.e(TAG, "User is null after successful sign in");
                            callback.onError("User is null after successful sign in");
                        }
                    } else {
                        Log.e(TAG, "Authentication failed", task.getException());
                        callback.onError("Authentication failed: " + task.getException().getMessage());
                    }
                });
    }

    private void updateUserProfile(FirebaseUser user, AuthCallback callback) {
        Map<String, Object> userData = new HashMap<>();
        userData.put("name", user.getDisplayName());
        userData.put("email", user.getEmail());
        userData.put("photoUrl", user.getPhotoUrl() != null ? user.getPhotoUrl().toString() : null);
        userData.put("lastLogin", System.currentTimeMillis());

        db.collection("users").document(user.getUid())
                .set(userData)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "User profile updated successfully");
                    saveUserDataToPrefs(user);
                    callback.onSuccess(user);
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Error updating user profile", e);
                    callback.onError("Failed to update user profile: " + e.getMessage());
                });
    }

    private void saveUserDataToPrefs(FirebaseUser user) {
        context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
                .edit()
                .putString("userId", user.getUid())
                .putString("token", user.getIdToken(false).getResult().getToken())
                .putString("name", user.getDisplayName())
                .putString("email", user.getEmail())
                .apply();
        Log.d(TAG, "User data saved to SharedPreferences");
    }

    public void signOut() {
        mAuth.signOut();
        mGoogleSignInClient.signOut().addOnCompleteListener(task -> {
            context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
                    .edit()
                    .clear()
                    .apply();
            Log.d(TAG, "User signed out successfully");
        });
    }

    public FirebaseUser getCurrentUser() {
        return mAuth.getCurrentUser();
    }
} 