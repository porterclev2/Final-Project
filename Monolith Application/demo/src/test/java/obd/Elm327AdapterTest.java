package obd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

import org.junit.jupiter.api.Test;

import model.SensorType;

public class Elm327AdapterTest {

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
    Elm327Adapter adapter = new Elm327Adapter(connection);

    @Test
    public void testConstructorSendsNothing() {
        assertTrue(connection.sent.isEmpty());
    }

    @Test
    public void testInitialize() {
        adapter.initialize();
        assertEquals(List.of("ATZ", "ATE0", "ATSP0"), connection.sent);
    }

    @Test
    public void testReadSensorSendsPid() {
        connection.replies.put("010D", "41 0D 3C");
        adapter.readSensor(SensorType.SPEED);
        assertEquals("010D", connection.sent.get(connection.sent.size() - 1));
    }

    @Test
    public void testReadSensorSpeed() {
        connection.replies.put("010D", "41 0D 3C");
        assertEquals(OptionalDouble.of(60), adapter.readSensor(SensorType.SPEED));
    }

    @Test
    public void testReadSensorRpm() {
        connection.replies.put("010C", "41 0C 1A F8");
        assertEquals(OptionalDouble.of(1726), adapter.readSensor(SensorType.RPM));
    }

    @Test
    public void testReadSensorCoolant() {
        connection.replies.put("0105", "41 05 7B");
        assertEquals(OptionalDouble.of(83), adapter.readSensor(SensorType.COOLANT_TEMP));
    }

    @Test
    public void testReadSensorThrottle() {
        connection.replies.put("0111", "41 11 FF");
        assertEquals(OptionalDouble.of(100), adapter.readSensor(SensorType.THROTTLE));
    }

    @Test
    public void testReadSensorFuel() {
        connection.replies.put("012F", "41 2F 80");
        assertEquals(OptionalDouble.of(50.19607843137255), adapter.readSensor(SensorType.FUEL_LEVEL));
    }

    @Test
    public void testReadSensorSkipsTextBeforeHeader() {
        connection.replies.put("010D", "SEARCHING...\r41 0D 3C");
        assertEquals(OptionalDouble.of(60), adapter.readSensor(SensorType.SPEED));
    }

    @Test
    public void testReadSensorUnsupportedPidIsEmpty() {
        connection.replies.put("010D", "NO DATA");
        assertTrue(adapter.readSensor(SensorType.SPEED).isEmpty());
    }

    @Test
    public void testReadSensorShortReplyIsEmpty() {
        connection.replies.put("010C", "41 0C 1A");
        assertTrue(adapter.readSensor(SensorType.RPM).isEmpty());
    }

    @Test
    public void testReadSensorSimulatedConnection() {
        Elm327Adapter simulated = new Elm327Adapter(new SimulatedObdConnection());
        simulated.initialize();
        double speed = simulated.readSensor(SensorType.SPEED).getAsDouble();
        assertTrue(speed >= 40 && speed <= 80, "speed was " + speed);
        assertEquals(OptionalDouble.of(90), simulated.readSensor(SensorType.COOLANT_TEMP));
    }

    @Test
    public void testReadTroubleCodes() {
        connection.replies.put("03", "43 03 01 04 20 00 00");
        assertEquals(List.of("P0301", "P0420"), adapter.readTroubleCodes());
        assertEquals("03", connection.sent.get(connection.sent.size() - 1));
    }

    @Test
    public void testReadTroubleCodesWithCountByte() {
        connection.replies.put("03", "43 02 03 01 04 20");
        assertEquals(List.of("P0301", "P0420"), adapter.readTroubleCodes());
    }

    @Test
    public void testReadTroubleCodesLetters() {
        connection.replies.put("03", "43 41 23 81 23 C1 23");
        assertEquals(List.of("C0123", "B0123", "U0123"), adapter.readTroubleCodes());
    }

    @Test
    public void testReadTroubleCodesNone() {
        connection.replies.put("03", "43 00 00 00 00 00 00");
        assertTrue(adapter.readTroubleCodes().isEmpty());
    }

    @Test
    public void testReadTroubleCodesWithoutHeader() {
        connection.replies.put("03", "NO DATA");
        assertTrue(adapter.readTroubleCodes().isEmpty());
    }
}
