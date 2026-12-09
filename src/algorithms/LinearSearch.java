package algorithms;

import model.Vehicle;
import model.Customer;


public class LinearSearch {

    public static class SearchResult<T> {
        public T item;
        public int index;
        public int comparisons;
        public boolean found;

        public SearchResult(T item, int index, int comparisons, boolean found) {
            this.item = item;
            this.index = index;
            this.comparisons = comparisons;
            this.found = found;
        }
    }

    /**
     * Searches for a Vehicle by registration number in an array of vehicles.
     */
    public static SearchResult<Vehicle> searchVehicle(Vehicle[] vehicles, String targetRegNumber) {
        if (vehicles == null || targetRegNumber == null) {
            return new SearchResult<>(null, -1, 0, false);
        }

        String target = targetRegNumber.toUpperCase().trim();
        int comparisons = 0;

        System.out.println("  [Linear Search] Beginning sequential scan across " + vehicles.length + " records...");

        for (int i = 0; i < vehicles.length; i++) {
            comparisons++;
            if (vehicles[i] != null) {
                String currentReg = vehicles[i].getRegistrationNumber().toUpperCase().trim();
                System.out.printf("    Comparison #%d: Checking index [%d] -> '%s'", comparisons, i, currentReg);
                if (currentReg.equals(target)) {
                    System.out.println(" <-- [MATCH FOUND!]");
                    return new SearchResult<>(vehicles[i], i, comparisons, true);
                } else {
                    System.out.println(" (Mismatch)");
                }
            }
        }

        System.out.printf("    Target '%s' not found after %d comparisons.%n", target, comparisons);
        return new SearchResult<>(null, -1, comparisons, false);
    }

    /**
     * Searches for a Customer by Customer ID.
     */
    public static SearchResult<Customer> searchCustomer(Customer[] customers, String targetCustomerId) {
        if (customers == null || targetCustomerId == null) {
            return new SearchResult<>(null, -1, 0, false);
        }

        String target = targetCustomerId.toUpperCase().trim();
        int comparisons = 0;

        for (int i = 0; i < customers.length; i++) {
            comparisons++;
            if (customers[i] != null && customers[i].getCustomerId().equalsIgnoreCase(target)) {
                return new SearchResult<>(customers[i], i, comparisons, true);
            }
        }
        return new SearchResult<>(null, -1, comparisons, false);
    }
}
