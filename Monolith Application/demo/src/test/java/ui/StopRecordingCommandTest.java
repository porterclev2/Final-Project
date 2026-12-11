package ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import obd.ConnectionFactory;

public class StopRecordingCommandTest extends ConsoleTestSupport {

    @Test
    public void testLabel() {
        assertEquals("Stop Recording", new StopRecordingCommand(facade).label());
    }

    @Test
    public void testExecuteWhenNotRecording() {
        assertEquals("Not recording", capture(new StopRecordingCommand(facade)::execute).strip());
    }

    @Test
    public void testExecuteSavesRecording() {
        facade.connect(ConnectionFactory.SIMULATED);
        facade.startRecording();
        String output = capture(new StopRecordingCommand(facade)::execute);
        assertTrue(output.strip().matches("Saved \\d+ readings"), output);
        assertEquals(1, facade.listSessions().size());
    }

    @Test
    public void testExecuteTwiceSavesOnce() {
        facade.connect(ConnectionFactory.SIMULATED);
        facade.startRecording();
        StopRecordingCommand command = new StopRecordingCommand(facade);
        capture(command::execute);
        assertEquals("Not recording", capture(command::execute).strip());
        assertEquals(1, facade.listSessions().size());
    }
}
