package analysis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import model.Reading;
import model.SensorType;
import model.Session;

public class MaxStatisticTest {

    Session session = new Session("trip", Instant.ofEpochMilli(0));

    @Test
    public void testConstructorAndName() {
        assertEquals("Max speed", new MaxStatistic(SensorType.SPEED).name());
        assertEquals("Max RPM", new MaxStatistic(SensorType.RPM).name());
        assertEquals("Max coolant", new MaxStatistic(SensorType.COOLANT_TEMP).name());
    }

    @Test
    public void testCalculateFindsMaxOfItsSensor() {
        session.add(new Reading(Instant.ofEpochMilli(0), SensorType.RPM, 1000));
        session.add(new Reading(Instant.ofEpochMilli(0), SensorType.SPEED, 200));
        session.add(new Reading(Instant.ofEpochMilli(1000), SensorType.RPM, 3000));
        session.add(new Reading(Instant.ofEpochMilli(2000), SensorType.RPM, 2000));
        assertEquals(3000.0, new MaxStatistic(SensorType.RPM).calculate(session).getAsDouble());
    }

    @Test
    public void testCalculateNegativeValues() {
        session.add(new Reading(Instant.ofEpochMilli(0), SensorType.COOLANT_TEMP, -20));
        session.add(new Reading(Instant.ofEpochMilli(1000), SensorType.COOLANT_TEMP, -5));
        assertEquals(-5.0, new MaxStatistic(SensorType.COOLANT_TEMP).calculate(session).getAsDouble());
    }

    @Test
    public void testCalculateWithoutSensorIsEmpty() {
        assertTrue(new MaxStatistic(SensorType.SPEED).calculate(session).isEmpty());
    }
}
