package service;

import datastructures.*;
import algorithms.*;
import model.*;


public class CarServiceManager {

    // Core Data Structures
    private final LinkedList<Customer> customerList;
    private final LinkedList<Vehicle> vehicleList;
    private final BinarySearchTree vehicleBST;
    private final Queue<ServiceRequest> normalQueue;
    private final PriorityQueue<ServiceRequest> priorityQueue;
    private final Stack<ServiceRecord> completedServiceStack;
    private final BinaryTree departmentTree;
    private final Graph serviceCenterMap;

    // Registries
    private final LinkedList<ServiceRequest> allRequests;
    private final LinkedList<Bill> allBills;
    private Mechanic[] mechanics;
    private int mechanicCount;
    private final DatabaseManager dbManager;

    // Operational Counters
    private int requestCounter = 100;
    private int invoiceCounter = 500;
    private double todaysRevenue = 0.0;
    private int completedTodayCount = 0;

    public CarServiceManager() {
        this.customerList = new LinkedList<>();
        this.vehicleList = new LinkedList<>();
        this.vehicleBST = new BinarySearchTree();
        this.normalQueue = new Queue<>();
        this.priorityQueue = new PriorityQueue<>();
        this.completedServiceStack = new Stack<>();
        this.allRequests = new LinkedList<>();
        this.allBills = new LinkedList<>();

        this.departmentTree = BinaryTree.buildDefaultHierarchy();
        this.serviceCenterMap = Graph.buildDefaultServiceCenterMap();

        this.mechanics = new Mechanic[20];
        this.mechanicCount = 0;

        this.dbManager = new DatabaseManager();

        seedInitialData();
        if (dbManager.isConnected()) {
            dbManager.loadDataIntoManager(this);
        }
    }

    /**
     * Seeds rich initial sample data to ensure immediate readiness for presentation and viva.
     */
    private void seedInitialData() {
        // 1. Seed Mechanics
        addMechanic(new Mechanic("M01", "Rajesh Kumar", "Engine", true, 0));
        addMechanic(new Mechanic("M02", "Sunil Verma", "Brake", true, 0));
        addMechanic(new Mechanic("M03", "Anil Sharma", "General", true, 0));
        addMechanic(new Mechanic("M04", "Vikram Patel", "Electrical", true, 0));
        addMechanic(new Mechanic("M05", "Dinesh Rao", "AC & Climate", true, 0));

        // 2. Seed Customers
        Customer c1 = new Customer("CUST101", "Aarav Mehta", "9876543210", "aarav@example.com");
        Customer c2 = new Customer("CUST102", "Diya Sharma", "9812345678", "diya@example.com");
        Customer c3 = new Customer("CUST103", "Rohan Gupta", "9900112233", "rohan@example.com");
        Customer c4 = new Customer("CUST104", "Sneha Nair", "9845098450", "sneha@example.com");
        Customer c5 = new Customer("CUST105", "Karthik Iyer", "9741234567", "karthik@example.com");
        customerList.add(c1);
        customerList.add(c2);
        customerList.add(c3);
        customerList.add(c4);
        customerList.add(c5);

        // 3. Seed Vehicles
        Vehicle v1 = new Vehicle("KA01AB1234", "CUST101", "Toyota", "Innova", 2020, "Diesel", 55000);
        Vehicle v2 = new Vehicle("KA05CD5678", "CUST102", "Honda", "City", 2021, "Petrol", 32000);
        Vehicle v3 = new Vehicle("KA03EF9012", "CUST103", "Hyundai", "Creta", 2022, "Diesel", 22000);
        Vehicle v4 = new Vehicle("KA04IJ7890", "CUST104", "Maruti", "Swift", 2019, "Petrol", 48000);
        Vehicle v5 = new Vehicle("KA08GH3456", "CUST105", "Tata", "Nexon", 2023, "EV", 12000);
        Vehicle v6 = new Vehicle("KA10KL1122", "CUST101", "Mahindra", "XUV700", 2022, "Diesel", 18000);

        // Add to Linked List and BST
        registerVehicleInternal(v1);
        registerVehicleInternal(v2);
        registerVehicleInternal(v3);
        registerVehicleInternal(v4);
        registerVehicleInternal(v5);
        registerVehicleInternal(v6);

        // 4. Seed Past History into Vehicles
        v1.addServiceRecord(new ServiceRecord("SR090", "2026-01-15", "Oil Change", "Anil Sharma", 2200.0, "COMPLETED"));
        v1.addServiceRecord(new ServiceRecord("SR095", "2026-05-10", "Brake Overhaul", "Sunil Verma", 4800.0, "COMPLETED"));
        v2.addServiceRecord(new ServiceRecord("SR092", "2026-03-20", "AC Servicing", "Dinesh Rao", 3500.0, "COMPLETED"));

        // 5. Seed Initial Stack (Recently Completed Services)
        completedServiceStack.push(new ServiceRecord("SR092", "2026-03-20", "AC Servicing", "Dinesh Rao", 3500.0, "COMPLETED"));
        completedServiceStack.push(new ServiceRecord("SR095", "2026-05-10", "Brake Overhaul", "Sunil Verma", 4800.0, "COMPLETED"));
        completedTodayCount = 2;
        todaysRevenue = 8300.0;

        // 6. Seed Active Service Requests in Queues
        createServiceRequest("KA01AB1234", "Engine Repair", PriorityLevel.EMERGENCY, 8500.0);
        createServiceRequest("KA05CD5678", "Brake Pad Replacement", PriorityLevel.HIGH, 3800.0);
        createServiceRequest("KA03EF9012", "Routine Oil Change", PriorityLevel.NORMAL, 2000.0);
        createServiceRequest("KA04IJ7890", "General Inspection", PriorityLevel.NORMAL, 1500.0);
    }

    private void registerVehicleInternal(Vehicle v) {
        vehicleList.add(v);
        vehicleBST.insert(v);
    }

    // ==========================================
    // 1. CUSTOMER MANAGEMENT
    // ==========================================

    public void addCustomer(String id, String name, String phone, String email) {
        if (findCustomerById(id) != null) {
            System.out.printf("  [Error] Customer ID '%s' already exists!%n", id);
            return;
        }
        Customer c = new Customer(id, name, phone, email);
        customerList.add(c);
        dbManager.saveCustomer(c);
        System.out.println("  [Success] Customer registered successfully!");
    }

    public Customer findCustomerById(String id) {
        Node<Customer> curr = customerList.getHead();
        while (curr != null) {
            if (curr.data.getCustomerId().equalsIgnoreCase(id.trim())) {
                return curr.data;
            }
            curr = curr.next;
        }
        return null;
    }

    public void displayAllCustomers() {
        System.out.println("=================================================");
        System.out.println("               REGISTERED CUSTOMERS              ");
        System.out.println("=================================================");
        customerList.display();
        System.out.println("=================================================");
    }

    // ==========================================
    // 2. VEHICLE MANAGEMENT
    // ==========================================

    public boolean registerVehicle(String regNumber, String custId, String brand, String model,
                                  int year, String fuelType, int mileage) {
        String cleanReg = regNumber.toUpperCase().trim();
        if (findVehicleLinear(cleanReg) != null) {
            System.out.printf("  [Error] Vehicle '%s' already registered!%n", cleanReg);
            return false;
        }
        if (findCustomerById(custId) == null) {
            System.out.printf("  [Warning] Customer ID '%s' is not registered. Please register customer first.%n", custId);
            return false;
        }
        Vehicle v = new Vehicle(cleanReg, custId, brand, model, year, fuelType, mileage);
        vehicleList.add(v);
        vehicleBST.insert(v);
        dbManager.saveVehicle(v);
        System.out.println("  [Success] Vehicle registered in Linked List and BST index.");
        return true;
    }

    public Vehicle findVehicleLinear(String regNumber) {
        Node<Vehicle> curr = vehicleList.getHead();
        while (curr != null) {
            if (curr.data.getRegistrationNumber().equalsIgnoreCase(regNumber.trim())) {
                return curr.data;
            }
            curr = curr.next;
        }
        return null;
    }

    public void displayAllVehicles() {
        System.out.println("=================================================");
        System.out.println("         REGISTERED VEHICLES (LINKED LIST)       ");
        System.out.println("=================================================");
        vehicleList.display();
        System.out.println("=================================================");
    }

    // ==========================================
    // 3. SERVICE REQUEST & QUEUE MANAGEMENT
    // ==========================================

    public ServiceRequest createServiceRequest(String vehicleNumber, String serviceType,
                                               PriorityLevel priority, double estCost) {
        String cleanReg = vehicleNumber.toUpperCase().trim();
        Vehicle v = findVehicleLinear(cleanReg);
        if (v == null) {
            System.out.printf("  [Error] Vehicle '%s' not registered! Please register vehicle first.%n", cleanReg);
            return null;
        }

        String sId = "SR" + (++requestCounter);
        ServiceRequest req = new ServiceRequest(sId, cleanReg, serviceType, priority, estCost);
        allRequests.add(req);

        // Priority routing: Emergency/High/Medium -> Priority Queue, Normal -> FIFO Queue
        if (priority == PriorityLevel.NORMAL) {
            normalQueue.enqueue(req);
            System.out.printf("  [Queue Assigned] Request %s assigned to NORMAL FIFO Queue.%n", sId);
        } else {
            priorityQueue.enqueue(req, priority.getRank());
            System.out.printf("  [Queue Assigned] Request %s assigned to PRIORITY Queue (%s - Rank %d).%n",
                    sId, priority.getDisplayName(), priority.getRank());
        }

        dbManager.saveServiceRequest(req);
        return req;
    }

    public void displayNormalQueue() {
        System.out.println("=================================================");
        System.out.println("           NORMAL SERVICE FIFO QUEUE             ");
        System.out.println("=================================================");
        normalQueue.display();
        System.out.println("=================================================");
    }

    public void displayPriorityQueue() {
        System.out.println("=================================================");
        System.out.println("            PRIORITY SERVICE QUEUE               ");
        System.out.println("=================================================");
        priorityQueue.display();
        System.out.println("=================================================");
    }

    /**
     * Selects and processes the next vehicle according to scheduling hierarchy:
     * 1. Priority Queue is always processed first (Emergency > High > Medium).
     * 2. Normal Queue is processed when Priority Queue is empty.
     * 3. Greedily allocates the best available mechanic.
     */
    public ServiceRequest processNextVehicle() {
        ServiceRequest nextReq = null;
        boolean fromPriority = false;

        if (!priorityQueue.isEmpty()) {
            nextReq = priorityQueue.dequeue();
            fromPriority = true;
        } else if (!normalQueue.isEmpty()) {
            nextReq = normalQueue.dequeue();
            fromPriority = false;
        } else {
            System.out.println("  [Info] Both Normal and Priority queues are empty! No waiting vehicles.");
            return null;
        }

        System.out.println("=================================================");
        System.out.printf("  DISPATCHING NEXT VEHICLE FOR SERVICE%n");
        System.out.printf("  Source: %s%n", (fromPriority ? "PRIORITY QUEUE (High Precedence)" : "NORMAL FIFO QUEUE"));
        System.out.printf("  Vehicle: %s | Service: %s | Priority: %s%n",
                nextReq.getVehicleNumber(), nextReq.getServiceType(), nextReq.getPriority().getDisplayName());
        System.out.println("=================================================");

        // Greedy mechanic allocation
        GreedyMechanicAllocation.AllocationResult alloc =
                GreedyMechanicAllocation.allocateMechanic(nextReq, getActiveMechanicsArray());

        if (alloc.success) {
            nextReq.setStatus(ServiceStatus.IN_SERVICE);
            System.out.printf("  [Status Updated] %s -> IN_SERVICE (Mechanic: %s)%n",
                    nextReq.getServiceId(), alloc.allocatedMechanic.getName());
            dbManager.updateServiceRequestStatus(nextReq.getServiceId(), ServiceStatus.IN_SERVICE, alloc.allocatedMechanic.getMechanicId());
            dbManager.saveMechanic(alloc.allocatedMechanic);
        } else {
            nextReq.setStatus(ServiceStatus.WAITING);
            // Put back into front/priority
            if (fromPriority) {
                priorityQueue.enqueue(nextReq, nextReq.getPriority().getRank());
            } else {
                normalQueue.enqueue(nextReq);
            }
            System.out.println("  [Warning] Request returned to queue due to mechanic unavailability.");
        }

        return nextReq;
    }

    // ==========================================
    // 4. SERVICE COMPLETION & BILLING
    // ==========================================

    public Bill completeService(String serviceId, double partsCost, double labourCost, double discount) {
        ServiceRequest req = findRequestById(serviceId);
        if (req == null) {
            System.out.printf("  [Error] Service Request '%s' not found.%n", serviceId);
            return null;
        }

        if (req.getStatus() == ServiceStatus.COMPLETED || req.getStatus() == ServiceStatus.BILLED) {
            System.out.printf("  [Info] Service '%s' is already completed/billed.%n", serviceId);
            return req.getBill();
        }

        // Release mechanic
        Mechanic mech = req.getAssignedMechanic();
        if (mech != null) {
            mech.releaseJob();
            System.out.printf("  [Mechanic Released] %s job completed. Workload reduced to %d.%n",
                    mech.getName(), mech.getCurrentWorkload());
            dbManager.saveMechanic(mech);
        }

        req.setStatus(ServiceStatus.COMPLETED);

        // Generate Bill
        String invId = "INV" + (++invoiceCounter);
        Bill bill = new Bill(invId, req.getVehicleNumber(), req.getServiceId(), req.getServiceType(),
                req.getEstimatedCost(), partsCost, labourCost, discount);
        req.setBill(bill);
        req.setStatus(ServiceStatus.BILLED);
        allBills.add(bill);

        // Append to Vehicle's linked list service history
        Vehicle veh = findVehicleLinear(req.getVehicleNumber());
        String mechName = (mech != null) ? mech.getName() : "General";
        ServiceRecord record = new ServiceRecord(req.getServiceId(), "2026-10-06",
                req.getServiceType(), mechName, bill.getTotalAmount(), "COMPLETED");
        if (veh != null) {
            veh.addServiceRecord(record);
        }

        // Push onto LIFO Stack (Recently Completed Services)
        completedServiceStack.push(record);
        completedTodayCount++;
        todaysRevenue += bill.getTotalAmount();

        // Persist completion and invoice to DB
        dbManager.updateServiceRequestStatus(req.getServiceId(), ServiceStatus.BILLED, (mech != null ? mech.getMechanicId() : null));
        dbManager.saveBill(bill);
        dbManager.saveServiceHistory(req.getVehicleNumber(), record);

        System.out.println("=================================================");
        System.out.println("       SERVICE COMPLETED & RECORD PUSHED TO STACK ");
        System.out.println("=================================================");
        bill.printInvoice();
        return bill;
    }

    public ServiceRequest findRequestById(String serviceId) {
        Node<ServiceRequest> curr = allRequests.getHead();
        while (curr != null) {
            if (curr.data.getServiceId().equalsIgnoreCase(serviceId.trim())) {
                return curr.data;
            }
            curr = curr.next;
        }
        return null;
    }

    public void displayAllServiceRequests() {
        System.out.println("=================================================");
        System.out.println("              ALL SERVICE REQUESTS               ");
        System.out.println("=================================================");
        allRequests.display();
        System.out.println("=================================================");
    }

    // ==========================================
    // 5. STACK OPERATIONS (RECENT COMPLETED)
    // ==========================================

    public void displayCompletedStack() {
        System.out.println("=================================================");
        System.out.println("     RECENT COMPLETED SERVICES (LIFO STACK)      ");
        System.out.println("=================================================");
        completedServiceStack.display();
        System.out.println("=================================================");
    }

    public ServiceRecord popCompletedService() {
        ServiceRecord popped = completedServiceStack.pop();
        if (popped == null) {
            System.out.println("  [Stack] Stack is empty! No recent services to pop.");
        } else {
            System.out.printf("  [Stack Pop] Removed top service record: %s%n", popped);
        }
        return popped;
    }

    public ServiceRecord peekCompletedService() {
        ServiceRecord top = completedServiceStack.peek();
        if (top == null) {
            System.out.println("  [Stack] Stack is empty.");
        } else {
            System.out.printf("  [Stack Peek] Top service record: %s%n", top);
        }
        return top;
    }

    // ==========================================
    // 6. MECHANIC MANAGEMENT
    // ==========================================

    public void addMechanic(Mechanic m) {
        if (mechanicCount >= mechanics.length) {
            Mechanic[] expanded = new Mechanic[mechanics.length * 2];
            System.arraycopy(mechanics, 0, expanded, 0, mechanics.length);
            mechanics = expanded;
        }
        mechanics[mechanicCount++] = m;
        if (dbManager != null) {
            dbManager.saveMechanic(m);
        }
    }

    public void displayAllMechanics() {
        System.out.println("=================================================");
        System.out.println("            SERVICE CENTER MECHANICS             ");
        System.out.println("=================================================");
        for (int i = 0; i < mechanicCount; i++) {
            System.out.printf("  [%d] %s%n", (i + 1), mechanics[i]);
        }
        System.out.println("=================================================");
    }

    public Mechanic[] getActiveMechanicsArray() {
        Mechanic[] active = new Mechanic[mechanicCount];
        System.arraycopy(mechanics, 0, active, 0, mechanicCount);
        return active;
    }

    // ==========================================
    // 7. SEARCHING OPERATIONS
    // ==========================================

    public LinearSearch.SearchResult<Vehicle> searchVehicleLinear(String regNumber) {
        Vehicle[] arr = vehicleList.toArray(Vehicle.class);
        return LinearSearch.searchVehicle(arr, regNumber);
    }

    public BinarySearch.SearchResult searchVehicleBinary(String regNumber) {
        Vehicle[] arr = vehicleList.toArray(Vehicle.class);
        // Step 1: Pre-sort the array using Insertion Sort
        InsertionSort.sortVehiclesByRegNumber(arr, false);
        // Step 2: Binary Search in O(log n)
        return BinarySearch.searchVehicle(arr, regNumber);
    }

    // ==========================================
    // 8. BST OPERATIONS
    // ==========================================

    public BinarySearchTree getVehicleBST() {
        return vehicleBST;
    }

    public BinarySearchTree.SearchResult searchVehicleBST(String regNumber) {
        return vehicleBST.search(regNumber);
    }

    public boolean deleteVehicleBST(String regNumber) {
        return vehicleBST.delete(regNumber);
    }

    // ==========================================
    // 9. TREE & GRAPH OPERATIONS
    // ==========================================

    public BinaryTree getDepartmentTree() {
        return departmentTree;
    }

    public Graph getServiceCenterMap() {
        return serviceCenterMap;
    }

    public void runBFS(String startArea) {
        BFS.traverse(serviceCenterMap, startArea);
    }

    // ==========================================
    // 10. SORTING OPERATIONS
    // ==========================================

    public void displaySortedVehicles() {
        Vehicle[] arr = vehicleList.toArray(Vehicle.class);
        System.out.println("=================================================");
        System.out.println("       SORTING VEHICLES (INSERTION SORT)         ");
        System.out.println("=================================================");
        InsertionSort.sortVehiclesByRegNumber(arr, true);
        System.out.println("\nSorted Vehicles Result:");
        for (int i = 0; i < arr.length; i++) {
            System.out.printf("  [%d] %s%n", (i + 1), arr[i]);
        }
        System.out.println("=================================================");
    }

    // ==========================================
    // 11. DASHBOARD
    // ==========================================

    public void displayDashboard() {
        int waitingCount = normalQueue.size() + priorityQueue.size();
        int emergencyCount = 0;
        // Count emergencies in priority queue
        ServiceRequest[] prArr = priorityQueue.toArray(ServiceRequest.class);
        for (ServiceRequest r : prArr) {
            if (r.getPriority() == PriorityLevel.EMERGENCY) {
                emergencyCount++;
            }
        }

        int inServiceCount = 0;
        Node<ServiceRequest> reqNode = allRequests.getHead();
        while (reqNode != null) {
            if (reqNode.data.getStatus() == ServiceStatus.IN_SERVICE) {
                inServiceCount++;
            }
            reqNode = reqNode.next;
        }

        int availableMech = 0;
        int busyMech = 0;
        for (int i = 0; i < mechanicCount; i++) {
            if (mechanics[i].isAvailable()) availableMech++;
            else busyMech++;
        }

        System.out.println("===========================================");
        System.out.println("          SERVICE CENTER DASHBOARD         ");
        System.out.println("===========================================");
        System.out.printf(" Total Customers       : %d%n", customerList.size());
        System.out.printf(" Total Vehicles        : %d%n", vehicleList.size());
        System.out.printf(" Waiting Vehicles      : %d (Normal: %d | Priority: %d)%n",
                waitingCount, normalQueue.size(), priorityQueue.size());
        System.out.printf(" Emergency Vehicles    : %d%n", emergencyCount);
        System.out.printf(" Vehicles In Service   : %d%n", inServiceCount);
        System.out.printf(" Completed Today       : %d%n", completedTodayCount);
        System.out.printf(" Available Mechanics   : %d%n", availableMech);
        System.out.printf(" Busy Mechanics        : %d%n", busyMech);
        System.out.printf(" Today's Revenue       : ₹%,.2f%n", todaysRevenue);
        System.out.println("===========================================");
    }

    // Getters
    public LinkedList<Vehicle> getVehicleList() {
        return vehicleList;
    }

    public LinkedList<Customer> getCustomerList() {
        return customerList;
    }

    public Queue<ServiceRequest> getNormalQueue() {
        return normalQueue;
    }

    public PriorityQueue<ServiceRequest> getPriorityQueue() {
        return priorityQueue;
    }

    public LinkedList<ServiceRequest> getAllRequests() {
        return allRequests;
    }

    public LinkedList<Bill> getAllBills() {
        return allBills;
    }

    public Stack<ServiceRecord> getCompletedServiceStack() {
        return completedServiceStack;
    }

    public DatabaseManager getDatabaseManager() {
        return dbManager;
    }

    public double getTodaysRevenue() {
        return todaysRevenue;
    }

    public int getCompletedTodayCount() {
        return completedTodayCount;
    }

    public int getMechanicCount() {
        return mechanicCount;
    }

    public Mechanic[] getMechanics() {
        return getActiveMechanicsArray();
    }
}
