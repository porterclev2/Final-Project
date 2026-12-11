package telescope;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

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
    public void testOnTaskPublishesStartedFirst() {
        worker(0.0).onTask(task, false);
        ArgumentCaptor<ObservationStarted> started = ArgumentCaptor.forClass(ObservationStarted.class);
        InOrder order = inOrder(publisher);
        order.verify(publisher).publish(eq(Routing.OBSERVATION_STARTED), started.capture());
        order.verify(publisher, atLeastOnce()).publish(eq(Routing.TELESCOPE_STATUS), any());
        assertEquals(TASK, started.getValue().taskId());
        assertEquals("scope-1", started.getValue().telescopeId());
    }

    @Test
    public void testOnTaskRunsEveryExposure() {
        worker(0.0).onTask(task, false);
        assertEquals(List.of(TelescopeMode.SLEWING, TelescopeMode.TRACKING, TelescopeMode.EXPOSING, TelescopeMode.TRACKING,
                TelescopeMode.EXPOSING, TelescopeMode.TRACKING, TelescopeMode.EXPOSING, TelescopeMode.TRACKING,
                TelescopeMode.PARKED), modes(9));
        ObservationCompleted result = completed();
        assertEquals(TASK, result.taskId());
        assertEquals("scope-1", result.telescopeId());
        assertEquals(3, result.exposuresTaken());
        assertTrue(result.success());
        assertEquals("Took 3 exposures", result.message());
    }

    @Test
    public void testStatusCarriesTaskUntilParked() {
        worker(0.0).onTask(task, false);
        List<TelescopeStatusChanged> statuses = reported(9);
        for (TelescopeStatusChanged status : statuses.subList(0, 8)) {
            assertEquals(TASK, status.taskId());
        }
        assertNull(statuses.get(8).taskId());
    }

    @Test
    public void testFaultOnFirstDeliveryRequeues() {
        TelescopeWorker worker = worker(1.0);
        IllegalStateException fault = assertThrows(IllegalStateException.class, () -> worker.onTask(task, false));
        assertEquals("Fault during exposure 1", fault.getMessage());
        assertEquals(List.of(TelescopeMode.SLEWING, TelescopeMode.TRACKING, TelescopeMode.FAULT, TelescopeMode.PARKED), modes(4));
        verify(publisher, never()).publish(eq(Routing.OBSERVATION_COMPLETED), any());
    }

    @Test
    public void testFaultOnRedeliveryReportsFailure() {
        worker(1.0).onTask(task, true);
        ObservationCompleted result = completed();
        assertFalse(result.success());
        assertEquals(0, result.exposuresTaken());
        assertEquals("Fault during exposure 1", result.message());
        assertEquals(TelescopeMode.PARKED, modes(4).get(3));
    }

    @Test
    public void testStatusPublishFailureIsIgnored() {
        doThrow(new AmqpConnectException(new RuntimeException("down"))).when(publisher).publish(eq(Routing.TELESCOPE_STATUS), any());
        worker(0.0).onTask(task, false);
        assertTrue(completed().success());
    }

    @Test
    public void testSecondTaskSlewsFromLastTarget() {
        TelescopeWorker worker = worker(0.0);
        worker.onTask(task, false);
        worker.onTask(ObservationTask.of(UUID.randomUUID(), "3901002", "(2026 XB4)", 5, 1, 30.0), false);
        verify(publisher, times(2)).publish(eq(Routing.OBSERVATION_COMPLETED), any());
    }
}
