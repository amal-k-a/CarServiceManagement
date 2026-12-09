package algorithms;

import model.Vehicle;

/**
 * Binary Search Implementation on Sorted Vehicle Records.
 * 
 * Divides the search interval in half each iteration by comparing
 * target key against the middle element.
 * 
 * Requirement:
 * The array of Vehicles MUST be pre-sorted by registration number.
 * 
 * Time Complexities (Viva reference):
 * - Best Case:    O(1) (Target is at the exact middle on first probe)
 * - Average Case: O(log n)
 * - Worst Case:   O(log n)
 * - Space Complexity: O(1) iterative implementation
 */
public class BinarySearch {

    public static class SearchResult {
        public Vehicle vehicle;
        public int index;
        public int comparisons;
        public boolean found;

        public SearchResult(Vehicle vehicle, int index, int comparisons, boolean found) {
            this.vehicle = vehicle;
            this.index = index;
            this.comparisons = comparisons;
            this.found = found;
        }
    }

    /**
     * Executes Binary Search on a sorted array of vehicles by registration number.
     * Displays iteration trace for viva demonstration.
     */
    public static SearchResult searchVehicle(Vehicle[] sortedVehicles, String targetRegNumber) {
        if (sortedVehicles == null || sortedVehicles.length == 0 || targetRegNumber == null) {
            return new SearchResult(null, -1, 0, false);
        }

        String target = targetRegNumber.toUpperCase().trim();
        int low = 0;
        int high = sortedVehicles.length - 1;
        int comparisons = 0;

        System.out.println("  [Binary Search] Searching in sorted array of " + sortedVehicles.length + " vehicles...");

        while (low <= high) {
            comparisons++;
            int mid = low + (high - low) / 2;
            Vehicle midVehicle = sortedVehicles[mid];
            String midReg = midVehicle.getRegistrationNumber().toUpperCase().trim();

            int cmp = target.compareTo(midReg);
            System.out.printf("    Probe #%d: [Low=%d, Mid=%d, High=%d] Checking '%s' vs Target '%s'%n",
                    comparisons, low, mid, high, midReg, target);

            if (cmp == 0) {
                System.out.println("    <-- [MATCH FOUND at index " + mid + "!]");
                return new SearchResult(midVehicle, mid, comparisons, true);
            } else if (cmp < 0) {
                System.out.println("        Target is smaller -> Searching Left Half");
                high = mid - 1;
            } else {
                System.out.println("        Target is larger  -> Searching Right Half");
                low = mid + 1;
            }
        }

        System.out.printf("    Target '%s' NOT FOUND after %d probes.%n", target, comparisons);
        return new SearchResult(null, -1, comparisons, false);
    }
}
