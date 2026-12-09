package model;

import datastructures.LinkedList;

/**
 * Represents a vehicle brought in for service.
 * Contains a custom Singly Linked List of ServiceRecord instances
 * to maintain complete service history.
 */
public class Vehicle {
    private String registrationNumber;
    private String customerId;
    private String brand;
    private String model;
    private int year;
    private String fuelType;
    private int mileage;
    private LinkedList<ServiceRecord> serviceHistory;

    public Vehicle(String registrationNumber, String customerId, String brand, String model,
                   int year, String fuelType, int mileage) {
        this.registrationNumber = registrationNumber.toUpperCase().trim();
        this.customerId = customerId;
        this.brand = brand;
        this.model = model;
        this.year = year;
        this.fuelType = fuelType;
        this.mileage = mileage;
        this.serviceHistory = new LinkedList<>();
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber.toUpperCase().trim();
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public String getFuelType() {
        return fuelType;
    }

    public void setFuelType(String fuelType) {
        this.fuelType = fuelType;
    }

    public int getMileage() {
        return mileage;
    }

    public void setMileage(int mileage) {
        this.mileage = mileage;
    }

    public LinkedList<ServiceRecord> getServiceHistory() {
        return serviceHistory;
    }

    public void addServiceRecord(ServiceRecord record) {
        serviceHistory.add(record);
    }

    public void displayHistory() {
        System.out.println("=================================================");
        System.out.printf(" Service History for Vehicle: %s (%s %s)%n", registrationNumber, brand, model);
        System.out.println("=================================================");
        if (serviceHistory.isEmpty()) {
            System.out.println("  No prior service history recorded.");
        } else {
            serviceHistory.display();
        }
        System.out.println("=================================================");
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Vehicle vehicle = (Vehicle) obj;
        return registrationNumber.equalsIgnoreCase(vehicle.registrationNumber);
    }

    @Override
    public String toString() {
        return String.format("[Reg: %-10s | %-10s %-12s | Year: %d | Fuel: %-6s | Mileage: %d km | CustID: %s]",
                registrationNumber, brand, model, year, fuelType, mileage, customerId);
    }
}
