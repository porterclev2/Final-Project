package telescope.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import common.events.ObservationTask;
import telescope.Telescope;
import telescope.hardware.Target;
import telescope.hardware.TelescopeFaultException;

public class ObservationSequencerTest {

    Telescope telescope = mock(Telescope.class);
    ObservationSequencer sequencer = new ObservationSequencer(telescope);
    ObservationTask task = ObservationTask.of(UUID.randomUUID(), "3901001", "(2026 XA1)", 9, 3, 20.0);

    @Test
    public void testConstructorStartsWithEmptyLog() {
        assertNotNull(new ObservationSequencer(telescope));
        assertEquals(List.of(), sequencer.log());
    }

    @Test
    public void testCommandsForSlewsExposesThenParks() {
        List<TelescopeCommand> commands = ObservationSequencer.commandsFor(task);
        assertEquals(5, commands.size());
        assertEquals(new SlewCommand(Target.forName("(2026 XA1)")).describe(), commands.get(0).describe());
        assertEquals("Expose 1 for 20.0 s", commands.get(1).describe());
        assertEquals("Expose 3 for 20.0 s", commands.get(3).describe());
        assertInstanceOf(ParkCommand.class, commands.get(4));
    }

    @Test
    public void testRunExecutesInOrderLogsAndCountsExposures() {
        assertEquals(3, sequencer.run(ObservationSequencer.commandsFor(task)));
        InOrder order = inOrder(telescope);
        order.verify(telescope).slew(Target.forName("(2026 XA1)"));
        order.verify(telescope, times(3)).expose(20.0);
        order.verify(telescope).park();
        assertEquals(5, sequencer.log().size());
        assertEquals("Park", sequencer.log().get(4));
    }

    @Test
    public void testFailedCommandStopsTheRunAndIsNotLogged() {
        doThrow(new TelescopeFaultException("Fault during exposure")).when(telescope).park();
        assertThrows(TelescopeFaultException.class, () -> sequencer.run(ObservationSequencer.commandsFor(task)));
        assertEquals(4, sequencer.log().size());
        assertEquals("Expose 3 for 20.0 s", sequencer.log().get(3));
    }

    @Test
    public void testEachRunStartsAFreshLog() {
        sequencer.run(ObservationSequencer.commandsFor(task));
        sequencer.run(List.of(new ParkCommand()));
        assertEquals(List.of("Park"), sequencer.log());
    }
}
