package service;

import model.*;
import datastructures.LinkedList;
import datastructures.Node;

import java.sql.*;


public class DatabaseManager {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/car_service_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "root";

    private boolean connected = false;

    public DatabaseManager() {
        testConnection();
    }

    private void testConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
                connected = (conn != null && !conn.isClosed());
                if (connected) {
                    System.out.println("  [MySQL] Successfully connected to database 'car_service_db'!");
                }
            }
        } catch (Exception e) {
            connected = false;
            System.err.println("  [MySQL Warning] Could not connect to MySQL: " + e.getMessage());
            System.err.println("  [MySQL Info] Operating in pure In-Memory Data Structure mode.");
        }
    }

    public boolean isConnected() {
        return connected;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    /**
     * Loads existing data from MySQL into the custom data structures on startup.
     */
    public void loadDataIntoManager(CarServiceManager manager) {
        if (!connected) return;

        try (Connection conn = getConnection()) {
            System.out.println("  [MySQL] Synchronizing database records into custom Data Structures...");

            // 1. Load Mechanics
            String mechSql = "SELECT * FROM mechanics";
            try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(mechSql)) {
                while (rs.next()) {
                    String id = rs.getString("mechanic_id");
                    String name = rs.getString("name");
                    String spec = rs.getString("specialization");
                    boolean avail = rs.getBoolean("available");
                    int load = rs.getInt("current_workload");
                    // Add if not already present
                    manager.addMechanic(new Mechanic(id, name, spec, avail, load));
                }
            }

            // 2. Load Customers
            String custSql = "SELECT * FROM customers";
            try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(custSql)) {
                while (rs.next()) {
                    String id = rs.getString("customer_id");
                    String name = rs.getString("name");
                    String phone = rs.getString("phone");
                    String email = rs.getString("email");
                    if (manager.findCustomerById(id) == null) {
                        manager.addCustomer(id, name, phone, email);
                    }
                }
            }

            // 3. Load Vehicles
            String vehSql = "SELECT * FROM vehicles";
            try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(vehSql)) {
                while (rs.next()) {
                    String reg = rs.getString("registration_number");
                    String cId = rs.getString("customer_id");
                    String brand = rs.getString("brand");
                    String model = rs.getString("model");
                    int year = rs.getInt("year");
                    String fuel = rs.getString("fuel_type");
                    int mileage = rs.getInt("mileage");

                    if (manager.findVehicleLinear(reg) == null) {
                        manager.registerVehicle(reg, cId, brand, model, year, fuel, mileage);
                    }
                }
            }

            // 4. Load Past Service History into Vehicles
            String histSql = "SELECT * FROM service_history ORDER BY history_id ASC";
            try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(histSql)) {
                while (rs.next()) {
                    String sId = rs.getString("service_id");
                    String reg = rs.getString("vehicle_number");
                    String sDate = rs.getString("service_date");
                    String sType = rs.getString("service_type");
                    String mechName = rs.getString("mechanic_name");
                    double cost = rs.getDouble("cost");
                    String status = rs.getString("status");

                    Vehicle v = manager.findVehicleLinear(reg);
                    if (v != null) {
                        v.addServiceRecord(new ServiceRecord(sId, sDate, sType, mechName, cost, status));
                    }
                }
            }

            System.out.println("  [MySQL] Data synchronization complete!");
        } catch (SQLException e) {
            System.err.println("  [MySQL Error] Failed loading initial data: " + e.getMessage());
        }
    }

    // ==========================================
    // PERSISTENCE OPERATIONS
    // ==========================================

    public void saveCustomer(Customer c) {
        if (!connected || c == null) return;
        String sql = "INSERT INTO customers (customer_id, name, phone, email) VALUES (?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE name=VALUES(name), phone=VALUES(phone), email=VALUES(email)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getCustomerId());
            ps.setString(2, c.getName());
            ps.setString(3, c.getPhone());
            ps.setString(4, c.getEmail());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("  [MySQL Error] Could not save customer: " + e.getMessage());
        }
    }

    public void saveVehicle(Vehicle v) {
        if (!connected || v == null) return;
        String sql = "INSERT INTO vehicles (registration_number, customer_id, brand, model, year, fuel_type, mileage) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE brand=VALUES(brand), model=VALUES(model), year=VALUES(year), fuel_type=VALUES(fuel_type), mileage=VALUES(mileage)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, v.getRegistrationNumber());
            ps.setString(2, v.getCustomerId());
            ps.setString(3, v.getBrand());
            ps.setString(4, v.getModel());
            ps.setInt(5, v.getYear());
            ps.setString(6, v.getFuelType());
            ps.setInt(7, v.getMileage());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("  [MySQL Error] Could not save vehicle: " + e.getMessage());
        }
    }

    public void saveServiceRequest(ServiceRequest req) {
        if (!connected || req == null) return;
        String sql = "INSERT INTO service_requests (service_id, vehicle_number, service_type, priority, priority_rank, estimated_cost, status, assigned_mechanic_id, request_timestamp) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE status=VALUES(status), assigned_mechanic_id=VALUES(assigned_mechanic_id)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, req.getServiceId());
            ps.setString(2, req.getVehicleNumber());
            ps.setString(3, req.getServiceType());
            ps.setString(4, req.getPriority().name());
            ps.setInt(5, req.getPriority().getRank());
            ps.setDouble(6, req.getEstimatedCost());
            ps.setString(7, req.getStatus().name());
            ps.setString(8, req.getAssignedMechanic() != null ? req.getAssignedMechanic().getMechanicId() : null);
            ps.setLong(9, req.getRequestTimestamp());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("  [MySQL Error] Could not save service request: " + e.getMessage());
        }
    }

    public void updateServiceRequestStatus(String serviceId, ServiceStatus status, String mechanicId) {
        if (!connected || serviceId == null) return;
        String sql = "UPDATE service_requests SET status = ?, assigned_mechanic_id = ? WHERE service_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setString(2, mechanicId);
            ps.setString(3, serviceId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("  [MySQL Error] Could not update service request: " + e.getMessage());
        }
    }

    public void saveBill(Bill bill) {
        if (!connected || bill == null) return;
        String sql = "INSERT INTO bills (invoice_id, vehicle_number, service_id, service_type, service_charge, parts_cost, labour_cost, discount, tax, total_amount) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE total_amount=VALUES(total_amount)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bill.getInvoiceId());
            ps.setString(2, bill.getVehicleNumber());
            ps.setString(3, bill.getServiceId());
            ps.setString(4, bill.getServiceType());
            ps.setDouble(5, bill.getServiceCharge());
            ps.setDouble(6, bill.getPartsCost());
            ps.setDouble(7, bill.getLabourCost());
            ps.setDouble(8, bill.getDiscount());
            ps.setDouble(9, bill.getTax());
            ps.setDouble(10, bill.getTotalAmount());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("  [MySQL Error] Could not save bill: " + e.getMessage());
        }
    }

    public void saveServiceHistory(String vehicleNumber, ServiceRecord record) {
        if (!connected || vehicleNumber == null || record == null) return;
        String sql = "INSERT INTO service_history (service_id, vehicle_number, service_date, service_type, mechanic_name, cost, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, record.getServiceId());
            ps.setString(2, vehicleNumber);
            ps.setString(3, record.getDate());
            ps.setString(4, record.getServiceType());
            ps.setString(5, record.getMechanicName());
            ps.setDouble(6, record.getCost());
            ps.setString(7, record.getStatus());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("  [MySQL Error] Could not save service history: " + e.getMessage());
        }
    }

    public void saveMechanic(Mechanic m) {
        if (!connected || m == null) return;
        String sql = "INSERT INTO mechanics (mechanic_id, name, specialization, available, current_workload) " +
                     "VALUES (?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE name=VALUES(name), specialization=VALUES(specialization), available=VALUES(available), current_workload=VALUES(current_workload)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getMechanicId());
            ps.setString(2, m.getName());
            ps.setString(3, m.getSpecialization());
            ps.setBoolean(4, m.isAvailable());
            ps.setInt(5, m.getCurrentWorkload());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("  [MySQL Error] Could not save mechanic: " + e.getMessage());
        }
    }
}
