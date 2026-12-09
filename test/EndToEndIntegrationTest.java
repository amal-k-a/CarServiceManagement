package test;

import service.CarServiceManager;
import model.*;
import datastructures.BinarySearchTree.SearchResult;
import algorithms.LinearSearch;
import algorithms.BinarySearch;

public class EndToEndIntegrationTest {
    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("      RUNNING END-TO-END INTEGRATION TEST SUITE   ");
        System.out.println("==================================================");

        CarServiceManager manager = new CarServiceManager();

        // 1. Verify Seed Data
        System.out.println("\n[Test 1] Verify Initial Seed State:");
        assert manager.getCustomerList().size() == 5 : "Customer count should be 5";
        assert manager.getVehicleList().size() == 6 : "Vehicle count should be 6";
        assert manager.getPriorityQueue().size() == 2 : "Priority queue should have 2 requests";
        assert manager.getNormalQueue().size() == 2 : "Normal queue should have 2 requests";
        System.out.println(" Initial seed state verified!");

        // 2. Register new customer and vehicle
        System.out.println("\n[Test 2] Customer & Vehicle Registration:");
        manager.addCustomer("CUST999", "Vikram Batra", "9988776655", "vikram@test.com");
        boolean regSuccess = manager.registerVehicle("KA51MN9999", "CUST999", "Tata", "Harrier", 2024, "Diesel", 5000);
        assert regSuccess : "Vehicle registration should succeed";
        // Check BST insertion
        SearchResult bstRes = manager.searchVehicleBST("KA51MN9999");
        assert bstRes.vehicle != null : "Vehicle must be found in BST index";
        System.out.println(" Registration and BST index verified!");

        // 3. Process Next Vehicle (Emergency Priority Request should be processed first)
        System.out.println("\n[Test 3] Priority Queue Precedence & Greedy Dispatch:");
        ServiceRequest dispatched = manager.processNextVehicle();
        assert dispatched != null : "Vehicle should be dispatched";
        assert dispatched.getPriority() == PriorityLevel.EMERGENCY : "Emergency request should be dispatched first";
        assert dispatched.getStatus() == ServiceStatus.IN_SERVICE : "Status should be IN_SERVICE";
        assert dispatched.getAssignedMechanic() != null : "A qualified mechanic should be assigned";
        System.out.printf(" Dispatched %s to Mechanic: %s%n", dispatched.getVehicleNumber(), dispatched.getAssignedMechanic().getName());

        // 4. Complete Service and Verify Stack & History
        System.out.println("\n[Test 4] Service Completion, Billing & Stack Push:");
        Bill bill = manager.completeService(dispatched.getServiceId(), 1500.0, 1000.0, 200.0);
        assert bill != null : "Bill must be generated";
        assert dispatched.getStatus() == ServiceStatus.BILLED : "Status must be BILLED";
        ServiceRecord topStack = manager.peekCompletedService();
        assert topStack != null && topStack.getServiceId().equals(dispatched.getServiceId()) : "Completed service must be on top of stack";
        System.out.println(" Service completion, stack push, and billing verified!");

        // 5. Searching Comparison (Linear Search vs Binary Search)
        System.out.println("\n[Test 5] Search Performance Comparison:");
        LinearSearch.SearchResult<Vehicle> lin = manager.searchVehicleLinear("KA04IJ7890");
        BinarySearch.SearchResult bin = manager.searchVehicleBinary("KA04IJ7890");
        assert lin.found && bin.found : "Both searches must find KA04IJ7890";
        System.out.printf(" Linear Search comparisons: %d | Binary Search probes: %d%n", lin.comparisons, bin.comparisons);

        // 6. Facility Graph BFS
        System.out.println("\n[Test 6] Facility Graph BFS Traversal:");
        manager.runBFS("Entry Gate");

        // 7. Dashboard Verification
        System.out.println("\n[Test 7] Service Center Dashboard:");
        manager.displayDashboard();

        System.out.println("\n==================================================");
        System.out.println(">>> ALL END-TO-END INTEGRATION TESTS PASSED! <<<");
        System.out.println("==================================================");
    }
}
