package com.example.womensaftey1;

import android.app.Dialog;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

public class DeleteContactDialog extends DialogFragment {

    private DeleteContactListener listener;

    public interface DeleteContactListener {
        void onConfirmDelete();
    }

    public void setListener(DeleteContactListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        return new AlertDialog.Builder(requireContext())
                .setTitle("Delete Contact")
                .setMessage("Are you sure you want to delete this contact?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    if (listener != null) {
                        listener.onConfirmDelete();
                    }
                })
                .setNegativeButton("Cancel", null)
                .create();
    }
}
