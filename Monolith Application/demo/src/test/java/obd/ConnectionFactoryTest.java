package obd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

public class ConnectionFactoryTest {

    @Test
    public void testSimulatedName() {
        assertEquals("SIMULATED", ConnectionFactory.SIMULATED);
    }

    @Test
    public void testScanDevicesEndsWithSimulated() {
        List<String> devices = ConnectionFactory.scanDevices();
        assertEquals(ConnectionFactory.SIMULATED, devices.get(devices.size() - 1));
    }

    @Test
    public void testCreateSimulated() {
        assertInstanceOf(SimulatedObdConnection.class, ConnectionFactory.create("SIMULATED"));
    }

    @Test
    public void testCreateSimulatedIgnoresCase() {
        assertInstanceOf(SimulatedObdConnection.class, ConnectionFactory.create("simulated"));
    }

    @Test
    public void testCreateUnknownDeviceThrows() {
        assertThrows(RuntimeException.class, () -> ConnectionFactory.create("NO-SUCH-ADAPTER"));
    }

    @Test
    public void testCreateUnknownDeviceExplainsWhy() {
        String message = assertThrows(IllegalStateException.class,
                () -> ConnectionFactory.create("NO-SUCH-ADAPTER")).getMessage();
        assertTrue(message.equals("Bluetooth is off") || message.equals("No device named NO-SUCH-ADAPTER"), message);
    }
}
