package analysis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import model.Reading;
import model.SensorType;
import model.Session;

public class DurationStatisticTest {

    DurationStatistic statistic = new DurationStatistic();
    Session session = new Session("trip", Instant.ofEpochMilli(0));

    @Test
    public void testName() {
        assertEquals("Duration", statistic.name());
    }

    @Test
    public void testCalculateUsesFirstAndLastReadingOfAnySensor() {
        session.add(new Reading(Instant.ofEpochMilli(2000), SensorType.SPEED, 30));
        session.add(new Reading(Instant.ofEpochMilli(500), SensorType.RPM, 900));
        session.add(new Reading(Instant.ofEpochMilli(3500), SensorType.COOLANT_TEMP, 85));
        assertEquals(3.0, statistic.calculate(session).getAsDouble());
    }

    @Test
    public void testCalculateSingleReadingIsZero() {
        session.add(new Reading(Instant.ofEpochMilli(1000), SensorType.SPEED, 30));
        assertEquals(0.0, statistic.calculate(session).getAsDouble());
    }

    @Test
    public void testCalculateEmptySessionIsEmpty() {
        assertTrue(statistic.calculate(session).isEmpty());
    }
}
