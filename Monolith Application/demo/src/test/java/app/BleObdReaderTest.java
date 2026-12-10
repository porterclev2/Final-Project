package app;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

public class BleObdReaderTest {

    BleObdReader simulated = createSimulated();
    BleObdReader disconnected = new BleObdReader();

    private BleObdReader createSimulated() {
        BleObdReader reader = new BleObdReader();
        reader.connect("SIMULATED");
        return reader;
    }

    @Test
    public void testConnectSimulatedIgnoresCase() {
        assertDoesNotThrow(() -> new BleObdReader().connect("simulated"));
    }

    @Test
    public void testReadSpeed() {
        double speed = simulated.read("speed");
        assertTrue(speed >= 40 && speed <= 80, "speed was " + speed);
    }

    @Test
    public void testReadRpm() {
        double rpm = simulated.read("rpm");
        assertTrue(rpm >= 1400 && rpm <= 2600, "rpm was " + rpm);
    }

    @Test
    public void testReadCoolant() {
        assertEquals(90, simulated.read("coolant"));
    }

    @Test
    public void testReadThrottle() {
        double throttle = simulated.read("throttle");
        assertTrue(throttle >= 10 && throttle <= 30, "throttle was " + throttle);
    }

    @Test
    public void testReadFuel() {
        assertEquals(62, simulated.read("fuel"));
    }

    @Test
    public void testReadUnknownSensorThrows() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> simulated.read("oil"));
        assertEquals("Unknown sensor: oil", e.getMessage());
    }

    @Test
    public void testReadWhenNotConnectedThrows() {
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> disconnected.read("speed"));
        assertEquals("Not connected", e.getMessage());
    }

    @Test
    public void testReadCodesSimulated() {
        assertEquals(List.of("P0301", "P0420"), simulated.readCodes());
    }

    @Test
    public void testReadCodesWhenNotConnectedThrows() {
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> disconnected.readCodes());
        assertEquals("Not connected", e.getMessage());
    }

    @Test
    public void testDescribeKnownCodes() {
        assertEquals("Coolant temperature below thermostat regulating temperature", disconnected.describeCode("P0128"));
        assertEquals("System too lean (bank 1)", disconnected.describeCode("P0171"));
        assertEquals("Random or multiple cylinder misfire detected", disconnected.describeCode("P0300"));
        assertEquals("Cylinder 1 misfire detected", disconnected.describeCode("P0301"));
        assertEquals("Cylinder 2 misfire detected", disconnected.describeCode("P0302"));
        assertEquals("Cylinder 3 misfire detected", disconnected.describeCode("P0303"));
        assertEquals("Cylinder 4 misfire detected", disconnected.describeCode("P0304"));
        assertEquals("Catalyst system efficiency below threshold (bank 1)", disconnected.describeCode("P0420"));
        assertEquals("Evaporative emission system small leak detected", disconnected.describeCode("P0442"));
        assertEquals("Evaporative emission system large leak detected", disconnected.describeCode("P0455"));
    }

    @Test
    public void testDescribeUnknownCode() {
        assertEquals("Unknown code", disconnected.describeCode("P9999"));
    }
}
