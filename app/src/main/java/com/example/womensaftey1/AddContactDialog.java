package com.example.womensaftey1;

import android.app.Dialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

public class AddContactDialog extends DialogFragment {

    private EditText editName, editPhone, editRelationship;
    private AddContactListener listener;

    public interface AddContactListener {
        void onContactAdded(String name, String phone, String relationship);
    }

    public void setListener(AddContactListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_contact, null);

        editName = view.findViewById(R.id.editTextName);
        editPhone = view.findViewById(R.id.editTextPhone);
        editRelationship = view.findViewById(R.id.editTextRelationship);

        return new AlertDialog.Builder(requireContext())
                .setTitle("Add Emergency Contact")
                .setView(view)
                .setPositiveButton("Add", (dialog, which) -> {
                    String name = editName.getText().toString().trim();
                    String phone = editPhone.getText().toString().trim();
                    String relationship = editRelationship.getText().toString().trim();

                    if (TextUtils.isEmpty(name) || TextUtils.isEmpty(phone) || TextUtils.isEmpty(relationship)) {
                        Toast.makeText(getContext(), "All fields are required", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (listener != null) {
                        listener.onContactAdded(name, phone, relationship);
                    }
                })
                .setNegativeButton("Cancel", null)
                .create();
    }
}
