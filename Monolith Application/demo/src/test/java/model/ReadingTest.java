package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.time.Instant;

import org.junit.jupiter.api.Test;

public class ReadingTest {

    Reading reading = new Reading(Instant.ofEpochMilli(1000), SensorType.SPEED, 42.5);

    @Test
    public void testConstructorAndTimestamp() {
        assertEquals(Instant.ofEpochMilli(1000), reading.timestamp());
    }

    @Test
    public void testSensor() {
        assertEquals(SensorType.SPEED, reading.sensor());
    }

    @Test
    public void testValue() {
        assertEquals(42.5, reading.value());
    }

    @Test
    public void testEquals() {
        assertEquals(new Reading(Instant.ofEpochMilli(1000), SensorType.SPEED, 42.5), reading);
        assertNotEquals(new Reading(Instant.ofEpochMilli(1000), SensorType.RPM, 42.5), reading);
    }

    @Test
    public void testToString() {
        assertEquals("Reading[timestamp=1970-01-01T00:00:01Z, sensor=SPEED, value=42.5]", reading.toString());
    }
}
