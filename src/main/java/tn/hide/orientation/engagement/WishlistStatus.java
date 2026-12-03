package tn.hide.orientation.engagement;

public enum WishlistStatus {
    INTERESTED("Intéressé"),
    PREPARING("En préparation"),
    APPLIED("Candidature envoyée"),
    ACCEPTED("Accepté"),
    REJECTED("Refusé");

    private final String label;

    WishlistStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public boolean canTransitionTo(WishlistStatus target) {
        if (target == null) return false;
        if (this == target) return true;
        return switch (this) {
            case INTERESTED -> target == PREPARING || target == APPLIED;
            case PREPARING -> target == APPLIED || target == INTERESTED;
            case APPLIED -> target == ACCEPTED || target == REJECTED || target == PREPARING;
            case ACCEPTED, REJECTED -> false;
        };
    }
}