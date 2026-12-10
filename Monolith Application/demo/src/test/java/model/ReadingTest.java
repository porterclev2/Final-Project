package model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class ReadingTest {

    Reading reading = new Reading(1000L, "speed", 42.5);

    @Test
    public void testConstructor() {
        assertEquals(1000L, reading.time);
        assertEquals("speed", reading.sensor);
        assertEquals(42.5, reading.value);
    }

    @Test
    public void testFieldsAreWritable() {
        reading.time = 2000L;
        reading.sensor = "rpm";
        reading.value = 1500;
        assertEquals(2000L, reading.time);
        assertEquals("rpm", reading.sensor);
        assertEquals(1500, reading.value);
    }

    @Test
    public void testToString() {
        assertEquals("1000 speed=42.5", reading.toString());
    }
}
