package ru.mirea.businesstripsystem.businesstripsystem.model;


public enum TripStatus {
    PLANNED("Запланирована"),
    APPROVED("Согласована"),
    IN_PROGRESS("В процессе"),
    COMPLETED("Завершена"),
    CANCELLED("Отменена");

    private final String displayName;

    TripStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean canTransitionTo(TripStatus target) {
        if (target == null) {
            return false;
        }

        return switch (this) {
            case PLANNED -> target == APPROVED || target == CANCELLED;
            case APPROVED -> target == IN_PROGRESS || target == CANCELLED;
            case IN_PROGRESS -> target == COMPLETED;
            case COMPLETED, CANCELLED -> false;
        };
    }
}
