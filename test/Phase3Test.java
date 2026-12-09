package test;

import algorithms.LinearSearch;
import algorithms.BinarySearch;
import algorithms.InsertionSort;
import model.Vehicle;

public class Phase3Test {
    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("           TESTING PHASE 3 IMPLEMENTATION         ");
        System.out.println("==================================================");

        Vehicle[] vehicles = new Vehicle[]{
            new Vehicle("KA08GH3456", "C03", "Tata", "Nexon", 2022, "EV", 15000),
            new Vehicle("KA03EF9012", "C02", "Hyundai", "Creta", 2021, "Diesel", 25000),
            new Vehicle("KA10KL1122", "C06", "Mahindra", "XUV700", 2023, "Diesel", 10000),
            new Vehicle("KA01AB1234", "C04", "Toyota", "Innova", 2019, "Diesel", 60000),
            new Vehicle("KA05CD5678", "C01", "Honda", "City", 2020, "Petrol", 30000)
        };

        // 1. Linear Search on unsorted array
        System.out.println("\n[1] Testing Linear Search for 'KA01AB1234':");
        LinearSearch.SearchResult<Vehicle> linRes = LinearSearch.searchVehicle(vehicles, "KA01AB1234");
        assert linRes.found : "Linear search should find KA01AB1234";
        System.out.println("Linear Search comparisons: " + linRes.comparisons);
        System.out.println("Linear Search Test PASSED!");

        // 2. Insertion Sort
        System.out.println("\n[2] Testing Insertion Sort on Vehicle Array:");
        InsertionSort.sortVehiclesByRegNumber(vehicles, true);
        System.out.println("Sorted Vehicles array:");
        for (int i = 0; i < vehicles.length; i++) {
            System.out.printf("  [%d] %s%n", i, vehicles[i].getRegistrationNumber());
        }
        assert vehicles[0].getRegistrationNumber().equals("KA01AB1234") : "First should be KA01AB1234";
        assert vehicles[4].getRegistrationNumber().equals("KA10KL1122") : "Last should be KA10KL1122";
        System.out.println("Insertion Sort Test PASSED!");

        // 3. Binary Search on sorted array
        System.out.println("\n[3] Testing Binary Search for 'KA05CD5678':");
        BinarySearch.SearchResult binRes = BinarySearch.searchVehicle(vehicles, "KA05CD5678");
        assert binRes.found : "Binary search should find KA05CD5678";
        System.out.printf("Binary Search comparisons: %d (vs Linear Search max %d)%n", binRes.comparisons, vehicles.length);
        System.out.println("Binary Search Test PASSED!");

        System.out.println("\n>>> ALL PHASE 3 TESTS PASSED SUCCESSFULLY! <<<");
    }
}
