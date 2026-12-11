package ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class ConnectCommandTest extends ConsoleTestSupport {

    @Test
    public void testLabel() {
        assertEquals("Connect", new ConnectCommand(facade, input()).label());
    }

    @Test
    public void testExecuteConnectsSimulated() {
        String output = capture(new ConnectCommand(facade, input("SIMULATED"))::execute);
        assertTrue(output.contains("Devices: "), output);
        assertTrue(output.contains("SIMULATED"), output);
        assertTrue(output.contains("Device name (VEEPEAK or SIMULATED): Connected to SIMULATED"), output);
        assertTrue(facade.isConnected());
    }

    @Test
    public void testExecuteUnknownDeviceExplains() {
        String output = capture(new ConnectCommand(facade, input("NO-SUCH-ADAPTER"))::execute);
        assertTrue(output.contains("No adapter found. Check ignition, adapter and that no phone is connected ("), output);
        assertFalse(facade.isConnected());
    }

    @Test
    public void testExecuteBlankNameUsesVeepeak() {
        String output = capture(new ConnectCommand(facade, input(""))::execute);
        assertFalse(output.contains("Connected to"), output);
        assertTrue(output.contains("No adapter found"), output);
    }
}
