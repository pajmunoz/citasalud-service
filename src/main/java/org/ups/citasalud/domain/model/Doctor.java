package org.ups.citasalud.domain.model;

import java.util.UUID;

public class Doctor {

    private UUID id;
    private String fullName;
    private String specialty;
    private String location;
    private boolean active;

    public Doctor() {}

    public Doctor(UUID id, String fullName, String specialty, String location, boolean active) {
        this.id = id;
        this.fullName = fullName;
        this.specialty = specialty;
        this.location = location;
        this.active = active;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
