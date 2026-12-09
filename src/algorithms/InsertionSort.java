package algorithms;

import model.Vehicle;
import model.ServiceRecord;
import model.ServiceRequest;


public class InsertionSort {

    /**
     * Sorts an array of Vehicles alphabetically by Registration Number using Insertion Sort.
     * Modifies the array in-place and prints passes for demonstration.
     */
    public static void sortVehiclesByRegNumber(Vehicle[] arr, boolean verbose) {
        if (arr == null || arr.length <= 1) return;

        int n = arr.length;
        if (verbose) {
            System.out.println("  [Insertion Sort] Sorting " + n + " vehicles by Registration Number...");
        }

        for (int i = 1; i < n; i++) {
            Vehicle key = arr[i];
            String keyReg = key.getRegistrationNumber().toUpperCase().trim();
            int j = i - 1;

            // Shift elements of arr[0..i-1] that are greater than key to one position ahead
            while (j >= 0 && arr[j].getRegistrationNumber().toUpperCase().trim().compareTo(keyReg) > 0) {
                arr[j + 1] = arr[j];
                j--;
            }
            arr[j + 1] = key;

            if (verbose) {
                System.out.printf("    Pass %d: Inserted '%s' at position %d%n", i, keyReg, (j + 1));
            }
        }
        if (verbose) {
            System.out.println("  [Insertion Sort] Completed successfully.");
        }
    }

    /**
     * Sorts an array of ServiceRecords by Cost using Insertion Sort.
     */
    public static void sortRecordsByCost(ServiceRecord[] arr, boolean ascending) {
        if (arr == null || arr.length <= 1) return;

        int n = arr.length;
        for (int i = 1; i < n; i++) {
            ServiceRecord key = arr[i];
            int j = i - 1;

            if (ascending) {
                while (j >= 0 && arr[j].getCost() > key.getCost()) {
                    arr[j + 1] = arr[j];
                    j--;
                }
            } else {
                while (j >= 0 && arr[j].getCost() < key.getCost()) {
                    arr[j + 1] = arr[j];
                    j--;
                }
            }
            arr[j + 1] = key;
        }
    }

    /**
     * Sorts ServiceRequests by Priority Rank (1=Emergency ... 4=Normal).
     */
    public static void sortRequestsByPriority(ServiceRequest[] arr) {
        if (arr == null || arr.length <= 1) return;

        int n = arr.length;
        for (int i = 1; i < n; i++) {
            ServiceRequest key = arr[i];
            int keyRank = key.getPriority().getRank();
            int j = i - 1;

            while (j >= 0 && arr[j].getPriority().getRank() > keyRank) {
                arr[j + 1] = arr[j];
                j--;
            }
            arr[j + 1] = key;
        }
    }
}
