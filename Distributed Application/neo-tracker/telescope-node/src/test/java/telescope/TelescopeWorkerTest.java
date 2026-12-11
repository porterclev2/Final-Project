package telescope;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.amqp.AmqpConnectException;

import common.events.ObservationCompleted;
import common.events.ObservationStarted;
import common.events.ObservationTask;
import common.events.TelescopeMode;
import common.events.TelescopeStatusChanged;
import common.messaging.EventPublisher;
import common.messaging.Routing;
import telescope.command.ObservationSequencer;
import telescope.hardware.TelescopeFaultException;

public class TelescopeWorkerTest {

    static final UUID TASK = UUID.fromString("00000000-0000-0000-0000-000000000001");

    EventPublisher publisher = mock(EventPublisher.class);
    ObservationTask task = ObservationTask.of(TASK, "3901001", "(2026 XA1)", 9, 3, 20.0);

    TelescopeWorker worker(double faultRate) {
        return new TelescopeWorker(publisher, "scope-1", 0.0, faultRate, 5);
    }

    List<TelescopeStatusChanged> reported(int count) {
        ArgumentCaptor<TelescopeStatusChanged> captor = ArgumentCaptor.forClass(TelescopeStatusChanged.class);
        verify(publisher, times(count)).publish(eq(Routing.TELESCOPE_STATUS), captor.capture());
        return captor.getAllValues();
    }

    List<TelescopeMode> modes(int count) {
        return reported(count).stream().map(TelescopeStatusChanged::mode).toList();
    }

    ObservationCompleted completed() {
        ArgumentCaptor<ObservationCompleted> captor = ArgumentCaptor.forClass(ObservationCompleted.class);
        verify(publisher).publish(eq(Routing.OBSERVATION_COMPLETED), captor.capture());
        return captor.getValue();
    }

    @Test
    public void testConstructor() {
        assertNotNull(worker(0.0));
    }

    @Test
    public void testConstructorWithParts() {
        Telescope telescope = mock(Telescope.class);
        assertNotNull(new TelescopeWorker(telescope, new ObservationSequencer(telescope), publisher, 0.0));
    }

    @Test
    public void testAnnounceReportsParked() {
        worker(0.0).announce();
        TelescopeStatusChanged status = reported(1).get(0);
        assertEquals("scope-1", status.telescopeId());
        assertEquals(TelescopeMode.PARKED, status.mode());
        assertNull(status.taskId());
    }

    @Test
    public void testAnnounceIgnoresUnreachableBroker() {
        doThrow(new AmqpConnectException(new RuntimeException("down"))).when(publisher).publish(eq(Routing.TELESCOPE_STATUS), any());
        worker(0.0).announce();
        reported(1);
    }

    @Test
    public void testTaskRunsTheCommandsAndReportsEachMode() {
        worker(0.0).onTask(task, false);
        assertEquals(List.of(TelescopeMode.SLEWING, TelescopeMode.TRACKING, TelescopeMode.EXPOSING, TelescopeMode.TRACKING,
                TelescopeMode.EXPOSING, TelescopeMode.TRACKING, TelescopeMode.EXPOSING, TelescopeMode.TRACKING,
                TelescopeMode.SLEWING, TelescopeMode.PARKED), modes(10));
        assertEquals(TASK, reported(10).get(0).taskId());
        assertNull(reported(10).get(9).taskId());
    }

    @Test
    public void testTaskPublishesStartedThenCompleted() {
        worker(0.0).onTask(task, false);
        InOrder order = inOrder(publisher);
        order.verify(publisher).publish(eq(Routing.OBSERVATION_STARTED), any(ObservationStarted.class));
        order.verify(publisher).publish(eq(Routing.OBSERVATION_COMPLETED), any(ObservationCompleted.class));
        ObservationCompleted result = completed();
        assertEquals(TASK, result.taskId());
        assertEquals("scope-1", result.telescopeId());
        assertEquals(3, result.exposuresTaken());
        assertTrue(result.success());
        assertEquals("Took 3 exposures", result.message());
    }

    @Test
    public void testFirstFaultRecoversAndRequeues() {
        TelescopeWorker worker = worker(1.0);
        assertThrows(TelescopeFaultException.class, () -> worker.onTask(task, false));
        assertEquals(List.of(TelescopeMode.SLEWING, TelescopeMode.TRACKING, TelescopeMode.EXPOSING, TelescopeMode.FAULT,
                TelescopeMode.PARKED), modes(5));
        verify(publisher, never()).publish(eq(Routing.OBSERVATION_COMPLETED), any());
    }

    @Test
    public void testFaultOnRedeliveredTaskReportsFailure() {
        worker(1.0).onTask(task, true);
        ObservationCompleted result = completed();
        assertFalse(result.success());
        assertEquals(0, result.exposuresTaken());
        assertEquals("Fault during exposure", result.message());
    }

    @Test
    public void testFailureCountsExposuresFromTheLog() {
        Telescope telescope = mock(Telescope.class);
        ObservationSequencer sequencer = mock(ObservationSequencer.class);
        when(telescope.id()).thenReturn("scope-1");
        when(sequencer.run(anyList())).thenThrow(new TelescopeFaultException("Fault during exposure"));
        when(sequencer.log()).thenReturn(List.of("Slew to (2026 XA1) at azimuth 1.0, altitude 20.0", "Expose 1 for 20.0 s",
                "Expose 2 for 20.0 s"));
        new TelescopeWorker(telescope, sequencer, publisher, 0.0).onTask(task, true);
        assertEquals(2, completed().exposuresTaken());
        InOrder order = inOrder(telescope);
        order.verify(telescope).startTask(TASK);
        order.verify(telescope).recover();
        order.verify(telescope).finishTask();
    }

    @Test
    public void testTaskIsFinishedAfterSuccess() {
        Telescope telescope = mock(Telescope.class);
        ObservationSequencer sequencer = mock(ObservationSequencer.class);
        when(sequencer.run(anyList())).thenReturn(3);
        new TelescopeWorker(telescope, sequencer, publisher, 0.0).onTask(task, false);
        verify(telescope).finishTask();
        verify(telescope, never()).recover();
        assertEquals(3, completed().exposuresTaken());
    }
}
