package com.example.womensaftey1;

import androidx.annotation.Nullable;

public class EmergencyContact {
    private String id;
    private String name;
    private String phone;
    private String relationship;

    // Constructor for new contacts (no ID yet)
    public EmergencyContact(String name, String phone, String relationship) {
        this.id = null;
        this.name = name;
        this.phone = phone;
        this.relationship = relationship;
    }

    // Constructor for backend contacts (with ID)
    public EmergencyContact(String id, String name, String phone, String relationship) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.relationship = relationship;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getRelationship() {
        return relationship;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setRelationship(String relationship) {
        this.relationship = relationship;
    }

    @Override
    public String toString() {
        return name + " (" + relationship + ")";
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        EmergencyContact other = (EmergencyContact) obj;

        // Use ID if available, fallback to phone
        if (id != null && other.id != null) {
            return id.equals(other.id);
        }

        return phone != null && phone.equals(other.phone);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : (phone != null ? phone.hashCode() : 0);
    }
}
