package model;

/**
 * Lifecycle status of a vehicle service request.
 */
public enum ServiceStatus {
    WAITING("Waiting in Queue"),
    INSPECTION("Under Technical Inspection"),
    ASSIGNED("Mechanic Assigned"),
    IN_SERVICE("Work In Progress"),
    COMPLETED("Service Completed"),
    BILLED("Bill Generated & Paid"),
    CANCELLED("Request Cancelled");

    private final String description;

    ServiceStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
