package common.events;

public enum ThreatLevel {
    NONE, LOW, ELEVATED, HIGH;

    public boolean isAtLeast(ThreatLevel other) {
        return compareTo(other) >= 0;
    }
}
