package model;

/**
 * Represents a mechanic employed at the service center.
 */
public class Mechanic {
    private String mechanicId;
    private String name;
    private String specialization; // e.g., "Engine", "Brake", "Electrical", "General"
    private boolean available;
    private int currentWorkload;    // Number of active vehicles assigned

    public Mechanic(String mechanicId, String name, String specialization, boolean available, int currentWorkload) {
        this.mechanicId = mechanicId;
        this.name = name;
        this.specialization = specialization;
        this.available = available;
        this.currentWorkload = currentWorkload;
    }

    public String getMechanicId() {
        return mechanicId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public int getCurrentWorkload() {
        return currentWorkload;
    }

    public void setCurrentWorkload(int currentWorkload) {
        this.currentWorkload = currentWorkload;
        if (this.currentWorkload >= 3) {
            this.available = false; // Max workload threshold
        }
    }

    public void assignJob() {
        this.currentWorkload++;
        if (this.currentWorkload >= 2) {
            this.available = false;
        }
    }

    public void releaseJob() {
        if (this.currentWorkload > 0) {
            this.currentWorkload--;
        }
        if (this.currentWorkload < 2) {
            this.available = true;
        }
    }

    @Override
    public String toString() {
        return String.format("[ID: %-5s | Name: %-16s | Specialization: %-15s | Status: %-11s | Workload: %d jobs]",
                mechanicId, name, specialization, (available ? "AVAILABLE" : "BUSY"), currentWorkload);
    }
}
