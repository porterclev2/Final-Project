package analysis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import model.Reading;
import model.SensorType;
import model.Session;

public class DistanceStatisticTest {

    DistanceStatistic statistic = new DistanceStatistic();
    Session session = new Session("trip", Instant.ofEpochMilli(0));

    @Test
    public void testName() {
        assertEquals("Distance", statistic.name());
    }

    @Test
    public void testCalculateIntegratesSpeedOverTime() {
        session.add(new Reading(Instant.ofEpochMilli(0), SensorType.SPEED, 36));
        session.add(new Reading(Instant.ofEpochMilli(1000), SensorType.RPM, 3000));
        session.add(new Reading(Instant.ofEpochMilli(1000), SensorType.SPEED, 72));
        session.add(new Reading(Instant.ofEpochMilli(3000), SensorType.SPEED, 0));
        assertEquals(0.05, statistic.calculate(session).getAsDouble(), 1e-9);
    }

    @Test
    public void testCalculateSingleSpeedReadingIsZero() {
        session.add(new Reading(Instant.ofEpochMilli(0), SensorType.SPEED, 50));
        assertEquals(0.0, statistic.calculate(session).getAsDouble());
    }

    @Test
    public void testCalculateWithoutSpeedIsEmpty() {
        session.add(new Reading(Instant.ofEpochMilli(0), SensorType.RPM, 900));
        assertTrue(statistic.calculate(session).isEmpty());
    }
}
