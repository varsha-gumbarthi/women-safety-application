package com.example.womensaftey1;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.common.SignInButton;
import com.google.firebase.auth.FirebaseUser;

public class ProfileFragment extends Fragment {
    private static final int RC_SIGN_IN = 9001;
    
    private ImageView profileImageView;
    private TextView nameTextView;
    private TextView emailTextView;
    private Button signOutButton;
    private SignInButton signInButton;
    private FirebaseAuthHelper authHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                           @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        // Initialize views
        profileImageView = view.findViewById(R.id.profileImageView);
        nameTextView = view.findViewById(R.id.nameTextView);
        emailTextView = view.findViewById(R.id.emailTextView);
        signOutButton = view.findViewById(R.id.signOutButton);
        signInButton = view.findViewById(R.id.signInButton);

        // Initialize Firebase Auth Helper
        authHelper = new FirebaseAuthHelper(requireContext());

        // Set up sign in button
        signInButton.setOnClickListener(v -> startGoogleSignIn());

        // Set up sign out button
        signOutButton.setOnClickListener(v -> signOut());

        // Check if user is already signed in
        updateUI(authHelper.getCurrentUser());

        return view;
    }

    private void startGoogleSignIn() {
        Intent signInIntent = authHelper.getSignInIntent();
        startActivityForResult(signInIntent, RC_SIGN_IN);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RC_SIGN_IN) {
            authHelper.handleSignInResult(data, new FirebaseAuthHelper.AuthCallback() {
                @Override
                public void onSuccess(FirebaseUser user) {
                    updateUI(user);
                    Toast.makeText(requireContext(), "Signed in successfully", Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onError(String error) {
                    Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void updateUI(FirebaseUser user) {
        if (user != null) {
            // User is signed in
            nameTextView.setText(user.getDisplayName());
            emailTextView.setText(user.getEmail());
            
            // Load profile image
            if (user.getPhotoUrl() != null) {
                Glide.with(this)
                        .load(user.getPhotoUrl())
                        .circleCrop()
                        .into(profileImageView);
            }

            signInButton.setVisibility(View.GONE);
            signOutButton.setVisibility(View.VISIBLE);
        } else {
            // User is signed out
            nameTextView.setText("Not signed in");
            emailTextView.setText("");
            profileImageView.setImageResource(R.drawable.ic_person);
            
            signInButton.setVisibility(View.VISIBLE);
            signOutButton.setVisibility(View.GONE);
        }
    }

    private void signOut() {
        authHelper.signOut();
        updateUI(null);
        Toast.makeText(requireContext(), "Signed out successfully", Toast.LENGTH_SHORT).show();
    }
} 