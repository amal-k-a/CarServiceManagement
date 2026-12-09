package test;

import algorithms.GreedyMechanicAllocation;
import algorithms.GreedyMechanicAllocation.AllocationResult;
import model.Mechanic;
import model.PriorityLevel;
import model.ServiceRequest;

public class Phase4Test {
    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("           TESTING PHASE 4 IMPLEMENTATION         ");
        System.out.println("==================================================");

        // Setup mechanics as per prompt scenario
        Mechanic[] mechanics = new Mechanic[]{
            new Mechanic("M01", "Rajesh Kumar", "Engine", true, 0),
            new Mechanic("M02", "Sunil Verma", "Brake", true, 0),
            new Mechanic("M03", "Anil Sharma", "General", true, 0),
            new Mechanic("M04", "Vikram Patel", "Electrical", true, 0)
        };

        // Incoming requests
        ServiceRequest reqA = new ServiceRequest("SR001", "KA01AB1234", "Engine Problem", PriorityLevel.EMERGENCY, 8500);
        ServiceRequest reqB = new ServiceRequest("SR002", "KA05CD5678", "Brake Problem", PriorityLevel.HIGH, 4200);
        ServiceRequest reqC = new ServiceRequest("SR003", "KA03EF9012", "General Service", PriorityLevel.NORMAL, 2500);

        // Test greedy allocations
        System.out.println("\n[Test 1] Allocating Vehicle A (Engine Problem):");
        AllocationResult resA = GreedyMechanicAllocation.allocateMechanic(reqA, mechanics);
        assert resA.success : "Vehicle A should be allocated";
        assert "M01".equals(resA.allocatedMechanic.getMechanicId()) : "M01 (Engine) should be chosen";

        System.out.println("\n[Test 2] Allocating Vehicle B (Brake Problem):");
        AllocationResult resB = GreedyMechanicAllocation.allocateMechanic(reqB, mechanics);
        assert resB.success : "Vehicle B should be allocated";
        assert "M02".equals(resB.allocatedMechanic.getMechanicId()) : "M02 (Brake) should be chosen";

        System.out.println("\n[Test 3] Allocating Vehicle C (General Service):");
        AllocationResult resC = GreedyMechanicAllocation.allocateMechanic(reqC, mechanics);
        assert resC.success : "Vehicle C should be allocated";
        assert "M03".equals(resC.allocatedMechanic.getMechanicId()) : "M03 (General) should be chosen";

        System.out.println("\n>>> ALL PHASE 4 TESTS PASSED SUCCESSFULLY! <<<");
    }
}
