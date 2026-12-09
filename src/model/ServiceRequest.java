package model;

/**
 * Represents an active service request submitted by a customer for their vehicle.
 */
public class ServiceRequest {
    private String serviceId;
    private String vehicleNumber;
    private String serviceType;
    private PriorityLevel priority;
    private double estimatedCost;
    private ServiceStatus status;
    private Mechanic assignedMechanic;
    private Bill bill;
    private long requestTimestamp;

    public ServiceRequest(String serviceId, String vehicleNumber, String serviceType,
                          PriorityLevel priority, double estimatedCost) {
        this.serviceId = serviceId;
        this.vehicleNumber = vehicleNumber.toUpperCase().trim();
        this.serviceType = serviceType;
        this.priority = priority;
        this.estimatedCost = estimatedCost;
        this.status = ServiceStatus.WAITING;
        this.assignedMechanic = null;
        this.bill = null;
        this.requestTimestamp = System.currentTimeMillis();
    }

    public String getServiceId() {
        return serviceId;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public String getServiceType() {
        return serviceType;
    }

    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
    }

    public PriorityLevel getPriority() {
        return priority;
    }

    public void setPriority(PriorityLevel priority) {
        this.priority = priority;
    }

    public double getEstimatedCost() {
        return estimatedCost;
    }

    public void setEstimatedCost(double estimatedCost) {
        this.estimatedCost = estimatedCost;
    }

    public ServiceStatus getStatus() {
        return status;
    }

    public void setStatus(ServiceStatus status) {
        this.status = status;
    }

    public Mechanic getAssignedMechanic() {
        return assignedMechanic;
    }

    public void setAssignedMechanic(Mechanic assignedMechanic) {
        this.assignedMechanic = assignedMechanic;
    }

    public Bill getBill() {
        return bill;
    }

    public void setBill(Bill bill) {
        this.bill = bill;
    }

    public long getRequestTimestamp() {
        return requestTimestamp;
    }

    @Override
    public String toString() {
        String mechName = (assignedMechanic != null) ? assignedMechanic.getName() : "Unassigned";
        return String.format("[Req #%-6s | Veh: %-10s | Type: %-16s | Priority: %-9s | Est: ₹%,7.2f | Status: %-12s | Mech: %s]",
                serviceId, vehicleNumber, serviceType, priority.getDisplayName(), estimatedCost, status.name(), mechName);
    }
}
