package model;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class SensorTypeTest {

    @Test
    public void testValuesOrder() {
        assertArrayEquals(new SensorType[] {SensorType.SPEED, SensorType.RPM, SensorType.COOLANT_TEMP,
                SensorType.THROTTLE, SensorType.FUEL_LEVEL}, SensorType.values());
    }

    @Test
    public void testLabel() {
        assertEquals("speed", SensorType.SPEED.label());
        assertEquals("rpm", SensorType.RPM.label());
        assertEquals("coolant", SensorType.COOLANT_TEMP.label());
        assertEquals("throttle", SensorType.THROTTLE.label());
        assertEquals("fuel", SensorType.FUEL_LEVEL.label());
    }

    @Test
    public void testPid() {
        assertEquals("010D", SensorType.SPEED.pid());
        assertEquals("010C", SensorType.RPM.pid());
        assertEquals("0105", SensorType.COOLANT_TEMP.pid());
        assertEquals("0111", SensorType.THROTTLE.pid());
        assertEquals("012F", SensorType.FUEL_LEVEL.pid());
    }

    @Test
    public void testUnit() {
        assertEquals("km/h", SensorType.SPEED.unit());
        assertEquals("rpm", SensorType.RPM.unit());
        assertEquals("C", SensorType.COOLANT_TEMP.unit());
        assertEquals("%", SensorType.THROTTLE.unit());
        assertEquals("%", SensorType.FUEL_LEVEL.unit());
    }

    @Test
    public void testDecodeSpeed() {
        assertEquals(60, SensorType.SPEED.decode("3C"));
        assertTrue(Double.isNaN(SensorType.SPEED.decode("3")));
    }

    @Test
    public void testDecodeRpm() {
        assertEquals(1726, SensorType.RPM.decode("1AF8"));
        assertTrue(Double.isNaN(SensorType.RPM.decode("1AF")));
    }

    @Test
    public void testDecodeCoolant() {
        assertEquals(83, SensorType.COOLANT_TEMP.decode("7B"));
        assertTrue(Double.isNaN(SensorType.COOLANT_TEMP.decode("")));
    }

    @Test
    public void testDecodeThrottle() {
        assertEquals(100, SensorType.THROTTLE.decode("FF"));
        assertTrue(Double.isNaN(SensorType.THROTTLE.decode("F")));
    }

    @Test
    public void testDecodeFuel() {
        assertEquals(50.19607843137255, SensorType.FUEL_LEVEL.decode("80"));
        assertTrue(Double.isNaN(SensorType.FUEL_LEVEL.decode("8")));
    }

    @Test
    public void testDecodeIgnoresTrailingBytes() {
        assertEquals(60, SensorType.SPEED.decode("3CFF"));
    }

    @Test
    public void testToString() {
        assertEquals("SPEED", SensorType.SPEED.toString());
        assertEquals("FUEL_LEVEL", SensorType.FUEL_LEVEL.toString());
    }
}
