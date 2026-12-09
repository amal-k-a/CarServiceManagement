package algorithms;

import model.Mechanic;
import model.ServiceRequest;


public class GreedyMechanicAllocation {

    public static class AllocationResult {
        public Mechanic allocatedMechanic;
        public boolean success;
        public String rationale;

        public AllocationResult(Mechanic mechanic, boolean success, String rationale) {
            this.allocatedMechanic = mechanic;
            this.success = success;
            this.rationale = rationale;
        }
    }

  
    public static AllocationResult allocateMechanic(ServiceRequest request, Mechanic[] mechanics) {
        if (request == null || mechanics == null || mechanics.length == 0) {
            return new AllocationResult(null, false, "Invalid request or empty mechanics registry.");
        }

        String requiredType = request.getServiceType();
        Mechanic bestMechanic = null;
        int highestScore = Integer.MIN_VALUE;
        String bestReason = "";

        System.out.println("=================================================");
        System.out.printf("  GREEDY ALLOCATION for Request: [%s] (%s)%n",
                request.getServiceId(), requiredType);
        System.out.println("=================================================");

        for (Mechanic m : mechanics) {
            if (m == null) continue;

            if (!m.isAvailable()) {
                System.out.printf("  Candidate %s (%s): UNAVAILABLE (Workload: %d) -> Skipped%n",
                        m.getMechanicId(), m.getName(), m.getCurrentWorkload());
                continue;
            }

            int score = calculateSuitabilityScore(m, requiredType);
            System.out.printf("  Candidate %s (%s, Spec: %-12s): Workload=%d | Greedy Score=%d%n",
                    m.getMechanicId(), m.getName(), m.getSpecialization(), m.getCurrentWorkload(), score);

            if (score > highestScore) {
                highestScore = score;
                bestMechanic = m;
                bestReason = String.format("Selected %s (%s) [Score: %d, Workload: %d jobs]",
                        m.getName(), m.getSpecialization(), score, m.getCurrentWorkload());
            }
        }

        if (bestMechanic != null && highestScore > 0) {
            bestMechanic.assignJob();
            request.setAssignedMechanic(bestMechanic);
            System.out.println("-------------------------------------------------");
            System.out.printf("  >>> GREEDY DECISION: %s <<<%n", bestReason);
            System.out.println("=================================================");
            return new AllocationResult(bestMechanic, true, bestReason);
        } else {
            System.out.println("-------------------------------------------------");
            System.out.println("  >>> GREEDY DECISION: No suitable mechanic currently available! <<<");
            System.out.println("=================================================");
            return new AllocationResult(null, false, "All qualified mechanics are currently busy.");
        }
    }

    /**
     * Calculates the greedy heuristic score for a mechanic.
     */
    private static int calculateSuitabilityScore(Mechanic m, String requiredService) {
        String spec = m.getSpecialization().toLowerCase();
        String req = requiredService.toLowerCase();

        int score = 0;

        // Specialization match
        if (req.contains(spec) || spec.contains(req)) {
            score += 100; // Exact specialization match
        } else if (spec.contains("general")) {
            score += 50;  // General mechanic can handle routine work
        } else {
            score += 10;  // Cross-trained mechanic fallback
        }

        score -= (m.getCurrentWorkload() * 15);

        return score;
    }
}
