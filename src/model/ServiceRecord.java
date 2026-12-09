package model;

/**
 * Historical record of a completed or past service.
 * Stored inside each Vehicle's custom Singly Linked List history.
 */
public class ServiceRecord {
    private String serviceId;
    private String date;
    private String serviceType;
    private String mechanicName;
    private double cost;
    private String status;

    public ServiceRecord(String serviceId, String date, String serviceType, String mechanicName, double cost, String status) {
        this.serviceId = serviceId;
        this.date = date;
        this.serviceType = serviceType;
        this.mechanicName = mechanicName;
        this.cost = cost;
        this.status = status;
    }

    public String getServiceId() {
        return serviceId;
    }

    public String getDate() {
        return date;
    }

    public String getServiceType() {
        return serviceType;
    }

    public String getMechanicName() {
        return mechanicName;
    }

    public double getCost() {
        return cost;
    }

    public String getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return String.format("[Service #%-6s | Date: %-10s | Type: %-16s | Mechanic: %-14s | Cost: ₹%,8.2f | Status: %s]",
                serviceId, date, serviceType, mechanicName, cost, status);
    }
}
