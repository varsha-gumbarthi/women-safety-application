package com.example.womensaftey1;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ContactsStorageHelper {
    private static final String TAG = "ContactsStorageHelper";
    private static final String PREFS_NAME = "emergency_contacts";
    private static final String KEY_CONTACTS = "contacts";

    private final SharedPreferences prefs;

    public ContactsStorageHelper(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void saveContacts(List<EmergencyContact> contacts) {
        try {
            JSONArray contactsArray = new JSONArray();
            for (EmergencyContact contact : contacts) {
                JSONObject contactJson = new JSONObject();
                contactJson.put("id", contact.getId());
                contactJson.put("name", contact.getName());
                contactJson.put("phone", contact.getPhone());
                contactJson.put("relationship", contact.getRelationship());
                contactsArray.put(contactJson);
            }

            prefs.edit()
                    .putString(KEY_CONTACTS, contactsArray.toString())
                    .apply();
        } catch (JSONException e) {
            Log.e(TAG, "Error saving contacts", e);
        }
    }

    public List<EmergencyContact> loadContacts() {
        List<EmergencyContact> contacts = new ArrayList<>();
        String contactsJson = prefs.getString(KEY_CONTACTS, null);

        if (contactsJson != null) {
            try {
                JSONArray contactsArray = new JSONArray(contactsJson);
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
            } catch (JSONException e) {
                Log.e(TAG, "Error loading contacts", e);
            }
        }

        return contacts;
    }

    public void clearContacts() {
        prefs.edit().remove(KEY_CONTACTS).apply();
    }
} 