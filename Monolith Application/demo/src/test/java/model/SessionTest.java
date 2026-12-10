package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

public class SessionTest {

    Instant start = Instant.ofEpochMilli(0);
    Session session = new Session("trip", start);
    Reading rpm = new Reading(start, SensorType.RPM, 1500);
    Reading speed = new Reading(start, SensorType.SPEED, 30);
    Reading laterRpm = new Reading(Instant.ofEpochMilli(1000), SensorType.RPM, 1600);

    @Test
    public void testConstructor() {
        assertEquals("trip", session.getName());
        assertEquals(start, session.getStartTime());
        assertTrue(session.getReadings().isEmpty());
    }

    @Test
    public void testGetName() {
        assertEquals("trip", session.getName());
    }

    @Test
    public void testGetStartTime() {
        assertEquals(start, session.getStartTime());
    }

    @Test
    public void testGetReadingsIsUnmodifiable() {
        session.add(speed);
        assertEquals(List.of(speed), session.getReadings());
        assertThrows(UnsupportedOperationException.class, () -> session.getReadings().add(rpm));
    }

    @Test
    public void testAdd() {
        session.add(rpm);
        session.add(speed);
        assertEquals(List.of(rpm, speed), session.getReadings());
    }

    @Test
    public void testReadingsFor() {
        session.add(rpm);
        session.add(speed);
        session.add(laterRpm);
        assertEquals(List.of(rpm, laterRpm), session.readingsFor(SensorType.RPM));
        assertTrue(session.readingsFor(SensorType.FUEL_LEVEL).isEmpty());
    }

    @Test
    public void testSensorsInOrderOfFirstReading() {
        session.add(rpm);
        session.add(speed);
        session.add(laterRpm);
        assertEquals(List.of(SensorType.RPM, SensorType.SPEED), List.copyOf(session.sensors()));
    }

    @Test
    public void testSize() {
        assertEquals(0, session.size());
        session.add(rpm);
        session.add(speed);
        assertEquals(2, session.size());
    }

    @Test
    public void testToString() {
        assertEquals("trip (0 readings)", session.toString());
        session.add(speed);
        session.add(rpm);
        assertEquals("trip (2 readings)", session.toString());
    }
}
