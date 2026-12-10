package obd;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import model.SensorType;

public class SimulatedObdConnectionTest {

    SimulatedObdConnection connection = new SimulatedObdConnection();

    private double decode(SensorType sensor) {
        String reply = connection.send(sensor.pid()).replaceAll("\\s", "");
        assertTrue(reply.startsWith("41" + sensor.pid().substring(2)), "reply was " + reply);
        return sensor.decode(reply.substring(4));
    }

    @Test
    public void testSendReset() {
        assertEquals("ELM327 v1.5", connection.send("ATZ"));
    }

    @Test
    public void testSendSetupCommands() {
        assertEquals("OK", connection.send("ATE0"));
        assertEquals("OK", connection.send("ATSP0"));
    }

    @Test
    public void testSendSpeed() {
        double speed = decode(SensorType.SPEED);
        assertTrue(speed >= 40 && speed <= 80, "speed was " + speed);
    }

    @Test
    public void testSendRpm() {
        double rpm = decode(SensorType.RPM);
        assertTrue(rpm >= 1400 && rpm <= 2600, "rpm was " + rpm);
    }

    @Test
    public void testSendCoolant() {
        assertEquals(90, decode(SensorType.COOLANT_TEMP));
    }

    @Test
    public void testSendThrottle() {
        double throttle = decode(SensorType.THROTTLE);
        assertTrue(throttle >= 9.5 && throttle <= 30.5, "throttle was " + throttle);
    }

    @Test
    public void testSendFuel() {
        assertEquals(62, Math.round(decode(SensorType.FUEL_LEVEL)));
    }

    @Test
    public void testSendTroubleCodes() {
        assertEquals("43 03 01 04 20 00 00", connection.send("03"));
    }

    @Test
    public void testSendUnknownCommand() {
        assertEquals("?", connection.send("ATXYZ"));
    }

    @Test
    public void testClose() {
        assertDoesNotThrow(() -> connection.close());
    }
}
