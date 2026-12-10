package analysis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

import org.junit.jupiter.api.Test;

import model.Reading;
import model.SensorType;
import model.Session;

public class TripSummaryTest {

    TripSummary summary = new TripSummary();
    Session session = new Session("trip", Instant.ofEpochMilli(0));

    @Test
    public void testConstructorRunsStatisticsInOrder() {
        assertEquals(List.of("Duration", "Distance", "Average speed", "Max speed", "Max RPM", "Max coolant"),
                List.copyOf(summary.calculate(session).keySet()));
    }

    @Test
    public void testCalculateValues() {
        session.add(new Reading(Instant.ofEpochMilli(0), SensorType.SPEED, 36));
        session.add(new Reading(Instant.ofEpochMilli(0), SensorType.RPM, 1000));
        session.add(new Reading(Instant.ofEpochMilli(0), SensorType.COOLANT_TEMP, 80));
        session.add(new Reading(Instant.ofEpochMilli(2000), SensorType.SPEED, 72));
        session.add(new Reading(Instant.ofEpochMilli(2000), SensorType.RPM, 3000));
        session.add(new Reading(Instant.ofEpochMilli(2000), SensorType.COOLANT_TEMP, 90));
        Map<String, OptionalDouble> results = summary.calculate(session);
        assertEquals(2.0, results.get("Duration").getAsDouble());
        assertEquals(0.02, results.get("Distance").getAsDouble(), 1e-9);
        assertEquals(54.0, results.get("Average speed").getAsDouble());
        assertEquals(72.0, results.get("Max speed").getAsDouble());
        assertEquals(3000.0, results.get("Max RPM").getAsDouble());
        assertEquals(90.0, results.get("Max coolant").getAsDouble());
    }

    @Test
    public void testCalculateMissingSensorsAreEmpty() {
        session.add(new Reading(Instant.ofEpochMilli(0), SensorType.SPEED, 36));
        Map<String, OptionalDouble> results = summary.calculate(session);
        assertTrue(results.get("Duration").isPresent());
        assertTrue(results.get("Max RPM").isEmpty());
        assertTrue(results.get("Max coolant").isEmpty());
    }

    @Test
    public void testCalculateEmptySessionIsAllEmpty() {
        assertTrue(summary.calculate(session).values().stream().allMatch(OptionalDouble::isEmpty));
    }
}
