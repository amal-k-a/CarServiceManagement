package model;

/**
 * Priority levels for car service requests.
 * Lower rank value indicates higher processing priority:
 * 1 = EMERGENCY (Brake/engine failure, safety critical)
 * 2 = HIGH (Serious mechanical issue)
 * 3 = MEDIUM (Repair request)
 * 4 = NORMAL (Oil change, general routine maintenance)
 */
public enum PriorityLevel {
    EMERGENCY(1, "Emergency"),
    HIGH(2, "High"),
    MEDIUM(3, "Medium"),
    NORMAL(4, "Normal");

    private final int rank;
    private final String displayName;

    PriorityLevel(int rank, String displayName) {
        this.rank = rank;
        this.displayName = displayName;
    }

    public int getRank() {
        return rank;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static PriorityLevel fromString(String input) {
        if (input == null) return NORMAL;
        String trimmed = input.trim().toUpperCase();
        switch (trimmed) {
            case "1":
            case "EMERGENCY":
                return EMERGENCY;
            case "2":
            case "HIGH":
                return HIGH;
            case "3":
            case "MEDIUM":
                return MEDIUM;
            case "4":
            case "NORMAL":
            default:
                return NORMAL;
        }
    }
}
