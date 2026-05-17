package com.example.womensaftey1;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class EmergencyContactsFragment extends Fragment {

    private RecyclerView recyclerView;
    private EmergencyContactsAdapter adapter;
    private List<EmergencyContact> contacts;
    private BackendConnection backendConnection;
    private ContactsStorageHelper storageHelper;
    private String token;
    private String userId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_emergency_contacts, container, false);

        // Initialize views
        recyclerView = view.findViewById(R.id.contacts_recycler_view);
        FloatingActionButton fab = view.findViewById(R.id.fab_add_contact);

        // Initialize data
        contacts = new ArrayList<>();
        adapter = new EmergencyContactsAdapter(contacts, this::showDeleteContactDialog);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        // Initialize helpers
        backendConnection = new BackendConnection(requireContext());
        storageHelper = new ContactsStorageHelper(requireContext());

        // Get user credentials from SharedPreferences
        token = requireContext().getSharedPreferences("user_prefs", 0)
                .getString("token", null);
        userId = requireContext().getSharedPreferences("user_prefs", 0)
                .getString("userId", null);

        // Load contacts from local storage first
        loadLocalContacts();

        // Then try to sync with backend
        if (token != null && userId != null) {
            syncContactsWithBackend();
        }

        // Set up FAB click listener
        fab.setOnClickListener(v -> showAddContactDialog());

        return view;
    }

    private void loadLocalContacts() {
        List<EmergencyContact> localContacts = storageHelper.loadContacts();
        contacts.clear();
        contacts.addAll(localContacts);
        adapter.notifyDataSetChanged();
    }

    private void syncContactsWithBackend() {
        backendConnection.getEmergencyContacts(userId, token, new BackendConnection.BackendCallback() {
            @Override
            public void onSuccess(JSONObject response) {
                try {
                    contacts.clear();
                    JSONArray contactsArray = response.getJSONArray("contacts");
                    for (int i = 0; i < contactsArray.length(); i++) {
                        JSONObject contactJson = contactsArray.getJSONObject(i);
                        EmergencyContact contact = new EmergencyContact(
                                contactJson.getString("id"),
                                contactJson.getString("name"),
                                contactJson.getString("phone"),
                                contactJson.getString("relationship")
                        );
                        contacts.add(contact);
                    }
                    // Save to local storage
                    storageHelper.saveContacts(contacts);
                    adapter.notifyDataSetChanged();
                } catch (JSONException e) {
                    showError("Error parsing contacts");
                }
            }

            @Override
            public void onError(String error) {
                showError(error);
            }
        });
    }

    private void showAddContactDialog() {
        AddContactDialog dialog = new AddContactDialog();
        dialog.setListener((name, phone, relationship) -> {
            EmergencyContact newContact = new EmergencyContact(name, phone, relationship);
            addContact(newContact);
        });
        dialog.show(getChildFragmentManager(), "AddContactDialog");
    }

    private void addContact(EmergencyContact contact) {
        if (token != null && userId != null) {
            backendConnection.addEmergencyContact(userId, token, contact, new BackendConnection.BackendCallback() {
                @Override
                public void onSuccess(JSONObject response) {
                    try {
                        String contactId = response.getString("id");
                        contact.setId(contactId);
                        contacts.add(contact);
                        // Save to local storage
                        storageHelper.saveContacts(contacts);
                        adapter.notifyItemInserted(contacts.size() - 1);
                        showSuccess("Contact added successfully");
                    } catch (JSONException e) {
                        showError("Error adding contact");
                    }
                }

                @Override
                public void onError(String error) {
                    showError(error);
                }
            });
        } else {
            // If not authenticated, just save locally
            contact.setId(String.valueOf(System.currentTimeMillis())); // Generate a temporary ID
            contacts.add(contact);
            storageHelper.saveContacts(contacts);
            adapter.notifyItemInserted(contacts.size() - 1);
            showSuccess("Contact added locally");
        }
    }

    private void showDeleteContactDialog(EmergencyContact contact) {
        DeleteContactDialog dialog = new DeleteContactDialog();
        dialog.setListener(() -> deleteContact(contact));
        dialog.show(getChildFragmentManager(), "DeleteContactDialog");
    }

    private void deleteContact(EmergencyContact contact) {
        if (token != null && userId != null) {
            backendConnection.deleteEmergencyContact(userId, token, contact.getId(), new BackendConnection.BackendCallback() {
                @Override
                public void onSuccess(JSONObject response) {
                    int position = contacts.indexOf(contact);
                    contacts.remove(contact);
                    // Update local storage
                    storageHelper.saveContacts(contacts);
                    adapter.notifyItemRemoved(position);
                    showSuccess("Contact deleted successfully");
                }

                @Override
                public void onError(String error) {
                    showError(error);
                }
            });
        } else {
            // If not authenticated, just delete locally
            int position = contacts.indexOf(contact);
            contacts.remove(contact);
            storageHelper.saveContacts(contacts);
            adapter.notifyItemRemoved(position);
            showSuccess("Contact deleted locally");
        }
    }

    private void showError(String message) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
    }

    private void showSuccess(String message) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
    }
}
