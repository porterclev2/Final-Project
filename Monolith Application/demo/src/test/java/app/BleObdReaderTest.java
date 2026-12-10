package app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import model.SensorType;
import obd.ObdConnection;
import obd.SimulatedObdConnection;

public class BleObdReaderTest {

    static class FakeConnection implements ObdConnection {
        final List<String> sent = new ArrayList<>();
        final Map<String, String> replies = new HashMap<>();

        @Override
        public String send(String command) {
            sent.add(command);
            return replies.getOrDefault(command, "OK");
        }

        @Override
        public void close() {
        }
    }

    FakeConnection connection = new FakeConnection();
    BleObdReader reader = new BleObdReader(connection);

    @Test
    public void testConstructorInitializesAdapter() {
        assertEquals(List.of("ATZ", "ATE0", "ATSP0"), connection.sent);
    }

    @Test
    public void testReadSendsPid() {
        connection.replies.put("010D", "41 0D 3C");
        reader.read(SensorType.SPEED);
        assertEquals("010D", connection.sent.get(connection.sent.size() - 1));
    }

    @Test
    public void testReadSpeed() {
        connection.replies.put("010D", "41 0D 3C");
        assertEquals(60, reader.read(SensorType.SPEED));
    }

    @Test
    public void testReadRpm() {
        connection.replies.put("010C", "41 0C 1A F8");
        assertEquals(1726, reader.read(SensorType.RPM));
    }

    @Test
    public void testReadCoolant() {
        connection.replies.put("0105", "41 05 7B");
        assertEquals(83, reader.read(SensorType.COOLANT_TEMP));
    }

    @Test
    public void testReadThrottle() {
        connection.replies.put("0111", "41 11 FF");
        assertEquals(100, reader.read(SensorType.THROTTLE));
    }

    @Test
    public void testReadFuel() {
        connection.replies.put("012F", "41 2F 80");
        assertEquals(50.19607843137255, reader.read(SensorType.FUEL_LEVEL));
    }

    @Test
    public void testReadSkipsTextBeforeHeader() {
        connection.replies.put("010D", "SEARCHING...\r41 0D 3C");
        assertEquals(60, reader.read(SensorType.SPEED));
    }

    @Test
    public void testReadUnsupportedPidReturnsNaN() {
        connection.replies.put("010D", "NO DATA");
        assertTrue(Double.isNaN(reader.read(SensorType.SPEED)));
    }

    @Test
    public void testReadSimulatedConnection() {
        BleObdReader simulated = new BleObdReader(new SimulatedObdConnection());
        double speed = simulated.read(SensorType.SPEED);
        assertTrue(speed >= 40 && speed <= 80, "speed was " + speed);
        assertEquals(90, simulated.read(SensorType.COOLANT_TEMP));
    }

    @Test
    public void testReadCodes() {
        connection.replies.put("03", "43 03 01 04 20 00 00");
        assertEquals(List.of("P0301", "P0420"), reader.readCodes());
        assertEquals("03", connection.sent.get(connection.sent.size() - 1));
    }

    @Test
    public void testReadCodesWithCountByte() {
        connection.replies.put("03", "43 02 03 01 04 20");
        assertEquals(List.of("P0301", "P0420"), reader.readCodes());
    }

    @Test
    public void testReadCodesLetters() {
        connection.replies.put("03", "43 41 23 81 23 C1 23");
        assertEquals(List.of("C0123", "B0123", "U0123"), reader.readCodes());
    }

    @Test
    public void testReadCodesNone() {
        connection.replies.put("03", "43 00 00 00 00 00 00");
        assertTrue(reader.readCodes().isEmpty());
    }

    @Test
    public void testReadCodesWithoutHeader() {
        connection.replies.put("03", "NO DATA");
        assertTrue(reader.readCodes().isEmpty());
    }

    @Test
    public void testDescribeKnownCodes() {
        assertEquals("Coolant temperature below thermostat regulating temperature", reader.describeCode("P0128"));
        assertEquals("System too lean (bank 1)", reader.describeCode("P0171"));
        assertEquals("Random or multiple cylinder misfire detected", reader.describeCode("P0300"));
        assertEquals("Cylinder 1 misfire detected", reader.describeCode("P0301"));
        assertEquals("Cylinder 2 misfire detected", reader.describeCode("P0302"));
        assertEquals("Cylinder 3 misfire detected", reader.describeCode("P0303"));
        assertEquals("Cylinder 4 misfire detected", reader.describeCode("P0304"));
        assertEquals("Catalyst system efficiency below threshold (bank 1)", reader.describeCode("P0420"));
        assertEquals("Evaporative emission system small leak detected", reader.describeCode("P0442"));
        assertEquals("Evaporative emission system large leak detected", reader.describeCode("P0455"));
    }

    @Test
    public void testDescribeUnknownCode() {
        assertEquals("Unknown code", reader.describeCode("P9999"));
    }
}
