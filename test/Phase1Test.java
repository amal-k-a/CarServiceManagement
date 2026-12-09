package test;

import datastructures.LinkedList;
import datastructures.Queue;
import datastructures.Stack;
import datastructures.PriorityQueue;
import model.*;

public class Phase1Test {
    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("           TESTING PHASE 1 IMPLEMENTATION         ");
        System.out.println("==================================================");

        // 1. Linked List Test
        System.out.println("\n[1] Testing Singly Linked List (Vehicles):");
        LinkedList<Vehicle> vehicleList = new LinkedList<>();
        Vehicle v1 = new Vehicle("KA01AB1234", "CUST001", "Toyota", "Innova", 2021, "Diesel", 45000);
        Vehicle v2 = new Vehicle("KA05CD5678", "CUST002", "Honda", "City", 2020, "Petrol", 32000);
        Vehicle v3 = new Vehicle("KA03EF9012", "CUST003", "Hyundai", "Creta", 2022, "Diesel", 18000);

        vehicleList.add(v1);
        vehicleList.add(v2);
        vehicleList.add(v3);
        vehicleList.display();
        System.out.println("Size: " + vehicleList.size());

        // Test delete
        System.out.println("Deleting KA05CD5678...");
        vehicleList.delete(v2);
        vehicleList.display();
        assert vehicleList.size() == 2 : "Size should be 2";
        System.out.println("Linked List Test PASSED!");

        // 2. Queue Test (FIFO)
        System.out.println("\n[2] Testing FIFO Queue (Normal Queue):");
        Queue<String> normalQueue = new Queue<>();
        normalQueue.enqueue("KA01AB1234");
        normalQueue.enqueue("KA03EF9012");
        normalQueue.enqueue("KA07XY4567");
        normalQueue.display();

        String firstOut = normalQueue.dequeue();
        System.out.println("Dequeued: " + firstOut);
        assert "KA01AB1234".equals(firstOut) : "First out should be KA01AB1234";
        System.out.println("Queue Test PASSED!");

        // 3. Stack Test (LIFO)
        System.out.println("\n[3] Testing LIFO Stack (Completed Services):");
        Stack<String> completedStack = new Stack<>();
        completedStack.push("Service #101");
        completedStack.push("Service #102");
        completedStack.push("Service #103");
        completedStack.push("Service #104");
        completedStack.display();

        String topOut = completedStack.pop();
        System.out.println("Popped: " + topOut);
        assert "Service #104".equals(topOut) : "Popped should be Service #104";
        System.out.println("Stack Test PASSED!");

        // 4. Priority Queue Test (Strict tie-breaking)
        System.out.println("\n[4] Testing Priority Queue (Priorities + FIFO order):");
        PriorityQueue<String> pq = new PriorityQueue<>();
        // As per prompt example:
        // Vehicle A -> Normal (4)
        // Vehicle B -> Emergency (1)
        // Vehicle C -> High (2)
        // Vehicle D -> Normal (4)
        pq.enqueue("Vehicle A (Normal)", PriorityLevel.NORMAL.getRank());
        pq.enqueue("Vehicle B (Emergency)", PriorityLevel.EMERGENCY.getRank());
        pq.enqueue("Vehicle C (High)", PriorityLevel.HIGH.getRank());
        pq.enqueue("Vehicle D (Normal)", PriorityLevel.NORMAL.getRank());

        pq.display();

        String p1 = pq.dequeue();
        String p2 = pq.dequeue();
        String p3 = pq.dequeue();
        String p4 = pq.dequeue();

        System.out.printf("Dequeue sequence:%n 1: %s%n 2: %s%n 3: %s%n 4: %s%n", p1, p2, p3, p4);
        assert p1.contains("Vehicle B") : "First should be B";
        assert p2.contains("Vehicle C") : "Second should be C";
        assert p3.contains("Vehicle A") : "Third should be A";
        assert p4.contains("Vehicle D") : "Fourth should be D";
        System.out.println("Priority Queue Test PASSED!");

        System.out.println("\n>>> ALL PHASE 1 TESTS PASSED SUCCESSFULLY! <<<");
    }
}
