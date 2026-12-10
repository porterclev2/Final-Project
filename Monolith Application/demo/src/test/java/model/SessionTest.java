package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class SessionTest {

    Session session = new Session("trip");

    @Test
    public void testConstructor() {
        assertEquals("trip", session.name);
        assertTrue(session.readings.isEmpty());
    }

    @Test
    public void testReadingsCanBeAdded() {
        Reading reading = new Reading(0L, "speed", 30);
        session.readings.add(reading);
        assertEquals(1, session.readings.size());
        assertSame(reading, session.readings.get(0));
    }

    @Test
    public void testToString() {
        assertEquals("trip (0 readings)", session.toString());
        session.readings.add(new Reading(0L, "speed", 30));
        session.readings.add(new Reading(0L, "rpm", 1500));
        assertEquals("trip (2 readings)", session.toString());
    }
}
