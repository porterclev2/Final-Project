package watch;

public record WatchRuleRequest(String owner, String minLevel, String kind, Double maxMissDistanceKm) {
}
