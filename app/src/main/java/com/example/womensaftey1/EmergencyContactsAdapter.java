package com.example.womensaftey1;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.*;

public class EmergencyContactsAdapter extends RecyclerView.Adapter<EmergencyContactsAdapter.ContactViewHolder> {
    private List<EmergencyContact> contacts;
    private OnContactDeleteListener deleteListener;

    public interface OnContactDeleteListener {
        void onDelete(EmergencyContact contact);
    }

    public EmergencyContactsAdapter(List<EmergencyContact> contacts, OnContactDeleteListener deleteListener) {
        this.contacts = contacts;
        this.deleteListener = deleteListener;
    }
    public List<EmergencyContact> getContacts(){
        return contacts;
    }
    public List<String> getPhoneNumbers() {
        List<String> numbers = new ArrayList<>();
        for (EmergencyContact contact : contacts) {
            numbers.add(contact.getPhone());
        }
        return numbers;
    }

    @NonNull
    @Override
    public ContactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_emergency_contact, parent, false);
        return new ContactViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ContactViewHolder holder, int position) {
        EmergencyContact contact = contacts.get(position);
        holder.nameTextView.setText(contact.getName());
        holder.phoneTextView.setText(contact.getPhone());
        holder.relationshipTextView.setText(contact.getRelationship());
        
        holder.deleteButton.setOnClickListener(v -> deleteListener.onDelete(contact));
    }


    @Override
    public int getItemCount() {
        return contacts.size();
    }

    static class ContactViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView;
        TextView phoneTextView;
        TextView relationshipTextView;
        ImageButton deleteButton;

        ContactViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.contactName);
            phoneTextView = itemView.findViewById(R.id.contactPhone);
            relationshipTextView = itemView.findViewById(R.id.contactRelationship);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }
    }
} 