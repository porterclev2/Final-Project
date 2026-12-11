package ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import obd.ConnectionFactory;

public class StartRecordingCommandTest extends ConsoleTestSupport {

    @Test
    public void testLabel() {
        assertEquals("Start Recording", new StartRecordingCommand(facade).label());
    }

    @Test
    public void testExecuteRequiresConnection() {
        String output = capture(new StartRecordingCommand(facade)::execute);
        assertEquals("Not connected. Choose Connect first", output.strip());
    }

    @Test
    public void testExecuteStartsRecording() {
        facade.connect(ConnectionFactory.SIMULATED);
        String output = capture(new StartRecordingCommand(facade)::execute);
        assertTrue(output.strip().matches("Recording session \\d{4}-\\d{2}-\\d{2}_\\d{2}-\\d{2}-\\d{2}"), output);
        facade.stopRecording();
    }

    @Test
    public void testExecuteTwiceSaysAlreadyRecording() {
        facade.connect(ConnectionFactory.SIMULATED);
        StartRecordingCommand command = new StartRecordingCommand(facade);
        capture(command::execute);
        assertEquals("Already recording", capture(command::execute).strip());
        facade.stopRecording();
    }
}
