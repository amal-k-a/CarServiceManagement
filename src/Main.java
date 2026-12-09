import java.util.Scanner;
import model.*;
import service.CarServiceManager;
import datastructures.BinarySearchTree;
import datastructures.BinarySearchTree.SearchResult;
import algorithms.LinearSearch;
import algorithms.BinarySearch;
import algorithms.GreedyMechanicAllocation;

/**
 * Main Application Class for Smart Car Service Center Management System.
 * 
 * Demonstrates:
 * 1. Singly Linked List (Vehicles, Customers, Service History)
 * 2. FIFO Queue (Normal Priority Service Waiting)
 * 3. Priority Queue (Emergency, High, Medium Requests with FIFO stability)
 * 4. LIFO Stack (Recently Completed Services / Operations)
 * 5. Hierarchical Binary Tree (Department Organization)
 * 6. Binary Search Tree (BST) (Vehicle Registration Index & Fast Lookup)
 * 7. Graph (Adjacency List layout of service center)
 * 8. BFS Traversal (Facility Exploration)
 * 9. Linear Search (Sequential scan with comparison count)
 * 10. Binary Search (O(log n) probe on sorted records)
 * 11. Insertion Sort (Manual in-place sorting)
 * 12. Greedy Algorithm (Mechanic Allocation)
 */
public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final CarServiceManager manager = new CarServiceManager();

    public static void main(String[] args) {
        System.out.println("****************************************************************");
        System.out.println("*      SMART CAR SERVICE CENTER MANAGEMENT SYSTEM             *");
        System.out.println("*        Data Structures & Algorithms Practical Project        *");
        System.out.println("****************************************************************");
        System.out.println("  [System Initialized] Pre-loaded with realistic demonstration data.");

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readIntInput("Enter your choice: ", -1);

            switch (choice) {
                case 1:
                    handleCustomerManagement();
                    break;
                case 2:
                    handleVehicleManagement();
                    break;
                case 3:
                    handleCreateServiceRequest();
                    break;
                case 4:
                    manager.displayNormalQueue();
                    break;
                case 5:
                    manager.displayPriorityQueue();
                    break;
                case 6:
                    manager.processNextVehicle();
                    break;
                case 7:
                    handleMechanicManagement();
                    break;
                case 8:
                    handleUpdateServiceStatus();
                    break;
                case 9:
                    handleCompleteService();
                    break;
                case 10:
                    handleViewBill();
                    break;
                case 11:
                    handleLinearSearch();
                    break;
                case 12:
                    handleBinarySearch();
                    break;
                case 13:
                    handleBSTOperations();
                    break;
                case 14:
                    handleViewServiceHistory();
                    break;
                case 15:
                    handleStackOperations();
                    break;
                case 16:
                    manager.getServiceCenterMap().displayGraph();
                    break;
                case 17:
                    handleBFSTraversal();
                    break;
                case 18:
                    manager.displaySortedVehicles();
                    break;
                case 19:
                    handleGreedyAllocationDemo();
                    break;
                case 20:
                    manager.displayDashboard();
                    break;
                case 21:
                    displayVivaComplexityGuide();
                    break;
                case 0:
                    System.out.println("\n  Thank you for using Smart Car Service Center System! Goodbye.");
                    running = false;
                    break;
                default:
                    System.out.println("  [Invalid Option] Please enter a valid menu number between 0 and 21.");
            }
            if (running) {
                System.out.println("\nPress ENTER to continue to Main Menu...");
                scanner.nextLine();
            }
        }
    }

    private static void printMainMenu() {
        System.out.println("\n========================================================");
        System.out.println("           SMART CAR SERVICE CENTER MAIN MENU           ");
        System.out.println("========================================================");
        System.out.println("  [1]  Customer Management");
        System.out.println("  [2]  Vehicle Management (Register & View)");
        System.out.println("  [3]  Create Service Request (Assign Priority)");
        System.out.println("  [4]  View Normal Service Queue (FIFO)");
        System.out.println("  [5]  View Priority Service Queue (Priority-Ordered)");
        System.out.println("  [6]  Process Next Vehicle (Greedy Dispatch)");
        System.out.println("  [7]  Mechanic Management (View & Add)");
        System.out.println("  [8]  Update Service Status");
        System.out.println("  [9]  Complete Service & Generate Bill");
        System.out.println("  [10] View Service Request & Bill Details");
        System.out.println("--------------------------------------------------------");
        System.out.println("  [11] Search Vehicle - Linear Search (O(n))");
        System.out.println("  [12] Search Vehicle - Binary Search (O(log n))");
        System.out.println("  [13] Vehicle BST Operations (Search, Delete, Traversals)");
        System.out.println("  [14] View Vehicle Service History (Linked List)");
        System.out.println("  [15] Stack Operations - Recently Completed (LIFO)");
        System.out.println("  [16] Service Center Graph (Adjacency List)");
        System.out.println("  [17] BFS Traversal (Facility Map Navigation)");
        System.out.println("  [18] Sort Vehicle Records (Insertion Sort)");
        System.out.println("  [19] Greedy Mechanic Allocation Demonstration");
        System.out.println("  [20] Service Center Dashboard");
        System.out.println("  [21] Viva & Algorithm Complexity Reference Guide");
        System.out.println("  [0]  Exit System");
        System.out.println("========================================================");
    }

    // 1. Customer Management
    private static void handleCustomerManagement() {
        System.out.println("\n--- CUSTOMER MANAGEMENT ---");
        System.out.println("1. View All Customers");
        System.out.println("2. Add New Customer");
        int sub = readIntInput("Select sub-option: ", 1);
        if (sub == 1) {
            manager.displayAllCustomers();
        } else if (sub == 2) {
            System.out.print("Enter Customer ID (e.g. CUST106): ");
            String id = scanner.nextLine().trim();
            System.out.print("Enter Full Name: ");
            String name = scanner.nextLine().trim();
            System.out.print("Enter Phone: ");
            String phone = scanner.nextLine().trim();
            System.out.print("Enter Email: ");
            String email = scanner.nextLine().trim();
            manager.addCustomer(id, name, phone, email);
        }
    }

    // 2. Vehicle Management
    private static void handleVehicleManagement() {
        System.out.println("\n--- VEHICLE MANAGEMENT ---");
        System.out.println("1. View All Vehicles (Linked List)");
        System.out.println("2. Register New Vehicle");
        int sub = readIntInput("Select sub-option: ", 1);
        if (sub == 1) {
            manager.displayAllVehicles();
        } else if (sub == 2) {
            System.out.print("Enter Registration Number (e.g. KA02MN4567): ");
            String reg = scanner.nextLine().trim();
            System.out.print("Enter Customer ID: ");
            String cId = scanner.nextLine().trim();
            System.out.print("Enter Brand (e.g. Maruti, Honda): ");
            String brand = scanner.nextLine().trim();
            System.out.print("Enter Model (e.g. Swift, City): ");
            String model = scanner.nextLine().trim();
            int year = readIntInput("Enter Manufacturing Year: ", 2022);
            System.out.print("Enter Fuel Type (Petrol/Diesel/EV): ");
            String fuel = scanner.nextLine().trim();
            int mileage = readIntInput("Enter Current Mileage (km): ", 20000);

            manager.registerVehicle(reg, cId, brand, model, year, fuel, mileage);
        }
    }

    // 3. Create Service Request
    private static void handleCreateServiceRequest() {
        System.out.println("\n--- CREATE SERVICE REQUEST ---");
        System.out.print("Enter Vehicle Registration Number: ");
        String reg = scanner.nextLine().trim();
        System.out.print("Enter Service Requirement (e.g. Brake Replacement, Engine Oil, AC Repair): ");
        String serviceType = scanner.nextLine().trim();

        System.out.println("\nSelect Priority Level:");
        System.out.println("  1. EMERGENCY (Major brake/engine breakdown, safety risk)");
        System.out.println("  2. HIGH      (Serious mechanical/electrical issue)");
        System.out.println("  3. MEDIUM    (General repair / component fix)");
        System.out.println("  4. NORMAL    (Routine oil change / periodic service)");
        int pChoice = readIntInput("Enter priority choice (1-4): ", 4);
        PriorityLevel priority = PriorityLevel.fromString(String.valueOf(pChoice));

        double estCost = readDoubleInput("Enter Estimated Base Cost (₹): ", 2500.0);
        manager.createServiceRequest(reg, serviceType, priority, estCost);
    }

    // 7. Mechanic Management
    private static void handleMechanicManagement() {
        System.out.println("\n--- MECHANIC MANAGEMENT ---");
        System.out.println("1. View All Mechanics");
        System.out.println("2. Add New Mechanic");
        int sub = readIntInput("Select sub-option: ", 1);
        if (sub == 1) {
            manager.displayAllMechanics();
        } else if (sub == 2) {
            System.out.print("Enter Mechanic ID (e.g. M06): ");
            String mId = scanner.nextLine().trim();
            System.out.print("Enter Mechanic Name: ");
            String name = scanner.nextLine().trim();
            System.out.print("Enter Specialization (Engine/Brake/Electrical/General/AC): ");
            String spec = scanner.nextLine().trim();
            manager.addMechanic(new Mechanic(mId, name, spec, true, 0));
            System.out.println("  [Success] Mechanic added successfully.");
        }
    }

    // 8. Update Service Status
    private static void handleUpdateServiceStatus() {
        System.out.print("Enter Service ID (e.g. SR101): ");
        String sId = scanner.nextLine().trim();
        ServiceRequest req = manager.findRequestById(sId);
        if (req == null) {
            System.out.println("  [Error] Service Request not found.");
            return;
        }
        System.out.println("Current Status: " + req.getStatus());
        System.out.println("Available Statuses: WAITING, INSPECTION, ASSIGNED, IN_SERVICE, COMPLETED, CANCELLED");
        System.out.print("Enter new status: ");
        String stStr = scanner.nextLine().trim().toUpperCase();
        try {
            ServiceStatus st = ServiceStatus.valueOf(stStr);
            req.setStatus(st);
            System.out.println("  [Success] Status updated to: " + st);
        } catch (IllegalArgumentException e) {
            System.out.println("  [Error] Invalid status name.");
        }
    }

    // 9. Complete Service & Bill
    private static void handleCompleteService() {
        System.out.print("Enter Service ID to Complete (e.g. SR101): ");
        String sId = scanner.nextLine().trim();
        ServiceRequest req = manager.findRequestById(sId);
        if (req == null) {
            System.out.println("  [Error] Service Request not found.");
            return;
        }
        double parts = readDoubleInput("Enter Spare Parts Cost (₹): ", 1200.0);
        double labour = readDoubleInput("Enter Labour Charges (₹): ", 800.0);
        double disc = readDoubleInput("Enter Discount (₹, 0 for none): ", 0.0);
        manager.completeService(sId, parts, labour, disc);
    }

    // 10. View Bill
    private static void handleViewBill() {
        System.out.print("Enter Service ID (e.g. SR101): ");
        String sId = scanner.nextLine().trim();
        ServiceRequest req = manager.findRequestById(sId);
        if (req == null) {
            System.out.println("  [Error] Service request not found.");
            return;
        }
        System.out.println(req);
        if (req.getBill() != null) {
            req.getBill().printInvoice();
        } else {
            System.out.println("  [Info] Bill not yet generated. Complete the service to produce invoice.");
        }
    }

    // 11. Linear Search
    private static void handleLinearSearch() {
        System.out.println("\n--- LINEAR SEARCH (SEQUENTIAL SCAN) ---");
        System.out.print("Enter Vehicle Registration Number to search: ");
        String reg = scanner.nextLine().trim();
        LinearSearch.SearchResult<Vehicle> res = manager.searchVehicleLinear(reg);
        if (res.found) {
            System.out.printf("  [Result] FOUND at index %d after %d comparisons!%n", res.index, res.comparisons);
            System.out.println("  Vehicle Details: " + res.item);
        } else {
            System.out.printf("  [Result] NOT FOUND after %d comparisons.%n", res.comparisons);
        }
        System.out.println("  Time Complexity: O(n) linear scan.");
    }

    // 12. Binary Search
    private static void handleBinarySearch() {
        System.out.println("\n--- BINARY SEARCH (LOGARITHMIC PROBE) ---");
        System.out.print("Enter Vehicle Registration Number to search: ");
        String reg = scanner.nextLine().trim();
        BinarySearch.SearchResult res = manager.searchVehicleBinary(reg);
        if (res.found) {
            System.out.printf("  [Result] FOUND at index %d after %d probe comparisons!%n", res.index, res.comparisons);
            System.out.println("  Vehicle Details: " + res.vehicle);
        } else {
            System.out.printf("  [Result] NOT FOUND after %d probe comparisons.%n", res.comparisons);
        }
        System.out.println("  Time Complexity: O(log n) on sorted array.");
    }

    // 13. BST Operations
    private static void handleBSTOperations() {
        BinarySearchTree bst = manager.getVehicleBST();
        System.out.println("\n--- VEHICLE BINARY SEARCH TREE (BST) OPERATIONS ---");
        System.out.println("1. Inorder Traversal (Alphabetically Sorted Sequence)");
        System.out.println("2. Preorder Traversal (Root -> Left -> Right)");
        System.out.println("3. Postorder Traversal (Left -> Right -> Root)");
        System.out.println("4. ASCII Visual Tree Display");
        System.out.println("5. Search Vehicle in BST");
        System.out.println("6. Delete Vehicle from BST");
        System.out.println("7. View Department Hierarchy Tree (General Binary Tree)");
        int sub = readIntInput("Select sub-option (1-7): ", 1);

        switch (sub) {
            case 1:
                bst.inorder();
                break;
            case 2:
                bst.preorder();
                break;
            case 3:
                bst.postorder();
                break;
            case 4:
                bst.printTree();
                break;
            case 5:
                System.out.print("Enter Registration Number to search in BST: ");
                String reg = scanner.nextLine().trim();
                SearchResult sr = bst.search(reg);
                if (sr.vehicle != null) {
                    System.out.printf("  [BST Search SUCCESS] Found in %d comparisons!%n", sr.comparisons);
                    System.out.println("  Details: " + sr.vehicle);
                } else {
                    System.out.printf("  [BST Search FAILED] Not found after %d comparisons.%n", sr.comparisons);
                }
                break;
            case 6:
                System.out.print("Enter Registration Number to delete from BST: ");
                String delReg = scanner.nextLine().trim();
                boolean del = bst.delete(delReg);
                if (del) {
                    System.out.println("  [Success] Node deleted successfully from BST.");
                    bst.inorder();
                } else {
                    System.out.println("  [Error] Vehicle not found in BST.");
                }
                break;
            case 7:
                manager.getDepartmentTree().printTree();
                manager.getDepartmentTree().inorder();
                break;
            default:
                System.out.println("  Invalid choice.");
        }
    }

    // 14. View Service History
    private static void handleViewServiceHistory() {
        System.out.print("Enter Vehicle Registration Number: ");
        String reg = scanner.nextLine().trim();
        Vehicle v = manager.findVehicleLinear(reg);
        if (v == null) {
            System.out.println("  [Error] Vehicle not found.");
            return;
        }
        v.displayHistory();
    }

    // 15. Stack Operations
    private static void handleStackOperations() {
        System.out.println("\n--- COMPLETED SERVICES (LIFO STACK) ---");
        System.out.println("1. View Full Stack (Top to Bottom)");
        System.out.println("2. Peek Top Record");
        System.out.println("3. Pop Top Record (Undo / Remove Recent)");
        int sub = readIntInput("Select sub-option: ", 1);
        if (sub == 1) {
            manager.displayCompletedStack();
        } else if (sub == 2) {
            manager.peekCompletedService();
        } else if (sub == 3) {
            manager.popCompletedService();
        }
    }

    // 17. BFS Traversal
    private static void handleBFSTraversal() {
        System.out.println("\n--- BREADTH-FIRST SEARCH (BFS) ON SERVICE CENTER GRAPH ---");
        System.out.println("Available Zones: Entry Gate, Inspection Area, Service Bay, Spare Parts Area, Washing Area, Billing Counter, Delivery Area");
        System.out.print("Enter starting zone [Default: 'Entry Gate']: ");
        String start = scanner.nextLine().trim();
        if (start.isEmpty()) start = "Entry Gate";
        manager.runBFS(start);
    }

    // 19. Greedy Allocation Demo
    private static void handleGreedyAllocationDemo() {
        System.out.println("\n--- GREEDY MECHANIC ALLOCATION SCENARIO ---");
        System.out.println("Demonstrating greedy decision making based on specialization and lowest workload:");
        System.out.println("Testing on synthetic incoming emergency brake request...");
        ServiceRequest demoReq = new ServiceRequest("DEMO_REQ", "KA05CD5678", "Brake Overhaul", PriorityLevel.EMERGENCY, 4500);
        GreedyMechanicAllocation.allocateMechanic(demoReq, manager.getActiveMechanicsArray());
    }

    // 21. Viva & Algorithm Complexity Reference Guide
    private static void displayVivaComplexityGuide() {
        System.out.println("==========================================================================================");
        System.out.println("                VIVA VOCE & DATA STRUCTURES COMPLEXITY REFERENCE GUIDE                     ");
        System.out.println("==========================================================================================");
        System.out.printf("%-20s | %-24s | %-16s | %s%n", "Data Structure / Algo", "Service Center Application", "Time Complexity", "Space Complexity");
        System.out.println("------------------------------------------------------------------------------------------");
        System.out.printf("%-20s | %-24s | %-16s | %s%n", "1. Singly Linked List", "Vehicle & Service History", "Insert O(1), Search O(n)", "O(n)");
        System.out.printf("%-20s | %-24s | %-16s | %s%n", "2. FIFO Queue", "Normal Priority Waiting", "Enqueue/Dequeue O(1)", "O(n)");
        System.out.printf("%-20s | %-24s | %-16s | %s%n", "3. Priority Queue", "Emergency/High Prioritization", "Enq O(n), Deq O(1)", "O(n)");
        System.out.printf("%-20s | %-24s | %-16s | %s%n", "4. LIFO Stack", "Recently Completed Services", "Push/Pop/Peek O(1)", "O(n)");
        System.out.printf("%-20s | %-24s | %-16s | %s%n", "5. Binary Tree", "Department Organization", "Traversal O(n)", "O(h)");
        System.out.printf("%-20s | %-24s | %-16s | %s%n", "6. Binary Search Tree", "Vehicle Reg. Number Index", "Avg O(log n), Worst O(n)", "O(h)");
        System.out.printf("%-20s | %-24s | %-16s | %s%n", "7. Graph (Adj List)", "Service Center Facility Map", "Add V/E O(1)", "O(V + E)");
        System.out.printf("%-20s | %-24s | %-16s | %s%n", "8. BFS Traversal", "Reachable Facility Zones", "O(V + E)", "O(V)");
        System.out.printf("%-20s | %-24s | %-16s | %s%n", "9. Linear Search", "Sequential Scan by ID/Reg", "O(n)", "O(1)");
        System.out.printf("%-20s | %-24s | %-16s | %s%n", "10. Binary Search", "Logarithmic Search on Reg", "O(log n)", "O(1)");
        System.out.printf("%-20s | %-24s | %-16s | %s%n", "11. Insertion Sort", "In-place vehicle sorting", "Best O(n), Worst O(n^2)", "O(1)");
        System.out.printf("%-20s | %-24s | %-16s | %s%n", "12. Greedy Algorithm", "Optimal Mechanic Allocation", "O(Mechanics) per step", "O(1)");
        System.out.println("==========================================================================================");
        System.out.println("Key Theoretical Insights for Viva:");
        System.out.println(" - Why custom structures? To demonstrate explicit memory node linking without java.util abstractions.");
        System.out.println(" - FIFO Queue vs Priority Queue: Queue guarantees pure arrival fairness; Priority Queue guarantees");
        System.out.println("   emergency safety-first handling while keeping FIFO order among equal-priority vehicles.");
        System.out.println(" - Linear vs Binary Search: Linear search works on any raw list in O(n); Binary Search requires");
        System.out.println("   an array sorted in advance (via Insertion Sort) to achieve lightning-fast O(log n) lookups.");
        System.out.println(" - BST Inorder Traversal: Performing inorder traversal on a BST inherently produces a sorted");
        System.out.println("   alphabetical list of registration numbers in O(n) without needing extra sorting!");
        System.out.println(" - Greedy Strategy: At each vehicle assignment step, greedily choose the highest scoring mechanic");
        System.out.println("   available right now based on specialization and lowest workload, avoiding complex global scheduling.");
        System.out.println("==========================================================================================");
    }

    // Helper Input Methods with Exception Safety
    private static int readIntInput(String prompt, int defaultVal) {
        System.out.print(prompt);
        String line = scanner.nextLine().trim();
        if (line.isEmpty()) return defaultVal;
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            System.out.println("  [Input Notice] Invalid number entered. Using default value: " + defaultVal);
            return defaultVal;
        }
    }

    private static double readDoubleInput(String prompt, double defaultVal) {
        System.out.print(prompt);
        String line = scanner.nextLine().trim();
        if (line.isEmpty()) return defaultVal;
        try {
            return Double.parseDouble(line);
        } catch (NumberFormatException e) {
            System.out.println("  [Input Notice] Invalid amount entered. Using default value: ₹" + defaultVal);
            return defaultVal;
        }
    }
}
