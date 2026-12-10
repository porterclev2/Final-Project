package analysis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import model.Reading;
import model.SensorType;
import model.Session;

public class AverageStatisticTest {

    Session session = new Session("trip", Instant.ofEpochMilli(0));

    @Test
    public void testConstructorAndName() {
        assertEquals("Average speed", new AverageStatistic(SensorType.SPEED).name());
        assertEquals("Average RPM", new AverageStatistic(SensorType.RPM).name());
        assertEquals("Average coolant", new AverageStatistic(SensorType.COOLANT_TEMP).name());
    }

    @Test
    public void testCalculateAveragesOnlyItsSensor() {
        session.add(new Reading(Instant.ofEpochMilli(0), SensorType.SPEED, 30));
        session.add(new Reading(Instant.ofEpochMilli(0), SensorType.RPM, 5000));
        session.add(new Reading(Instant.ofEpochMilli(1000), SensorType.SPEED, 60));
        assertEquals(45.0, new AverageStatistic(SensorType.SPEED).calculate(session).getAsDouble());
    }

    @Test
    public void testCalculateWithoutSensorIsEmpty() {
        session.add(new Reading(Instant.ofEpochMilli(0), SensorType.SPEED, 30));
        assertTrue(new AverageStatistic(SensorType.FUEL_LEVEL).calculate(session).isEmpty());
    }
}
