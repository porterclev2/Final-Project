package model;

import java.time.Instant;

public record Reading(Instant timestamp, SensorType sensor, double value) {
}
