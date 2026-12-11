package telescope;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.AmqpConnectException;

import common.events.TelescopeMode;
import common.events.TelescopeStatusChanged;
import common.messaging.EventPublisher;
import common.messaging.Routing;
import telescope.hardware.FaultInjector;
import telescope.hardware.Mount;
import telescope.hardware.Pacer;
import telescope.hardware.Target;
import telescope.hardware.TelescopeFaultException;
import telescope.state.TrackingState;

public class TelescopeTest {

    static final UUID TASK = UUID.fromString("00000000-0000-0000-0000-000000000001");
    static final Target TARGET = new Target("(2026 XA1)", 120.0, 45.0);

    Mount mount = new Mount(2.0);
    Pacer pacer = mock(Pacer.class);
    FaultInjector faults = mock(FaultInjector.class);
    EventPublisher publisher = mock(EventPublisher.class);
    Telescope telescope = new Telescope("scope-1", mount, pacer, faults, publisher);

    List<TelescopeStatusChanged> reported(int count) {
        ArgumentCaptor<TelescopeStatusChanged> captor = ArgumentCaptor.forClass(TelescopeStatusChanged.class);
        verify(publisher, times(count)).publish(eq(Routing.TELESCOPE_STATUS), captor.capture());
        return captor.getAllValues();
    }

    List<TelescopeMode> modes(int count) {
        return reported(count).stream().map(TelescopeStatusChanged::mode).toList();
    }

    @Test
    public void testConstructorStartsParked() {
        assertEquals("scope-1", telescope.id());
        assertEquals(TelescopeMode.PARKED, telescope.mode());
        verify(publisher, never()).publish(any(), any());
    }

    @Test
    public void testSlewMovesTheMountAndTracks() {
        telescope.slew(TARGET);
        verify(pacer).pause(60.0);
        assertEquals(120.0, mount.azimuth());
        assertEquals(List.of(TelescopeMode.SLEWING, TelescopeMode.TRACKING), modes(2));
        assertEquals(TelescopeMode.TRACKING, telescope.mode());
    }

    @Test
    public void testExposeWhileTracking() {
        telescope.slew(TARGET);
        telescope.expose(20.0);
        verify(faults).check("exposure");
        verify(pacer).pause(20.0);
        assertEquals(List.of(TelescopeMode.SLEWING, TelescopeMode.TRACKING, TelescopeMode.EXPOSING, TelescopeMode.TRACKING), modes(4));
    }

    @Test
    public void testExposeWhileParkedFails() {
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> telescope.expose(20.0));
        assertEquals("Not tracking a target", e.getMessage());
        verify(pacer, never()).pause(anyDouble());
    }

    @Test
    public void testFaultDuringExposureSetsFault() {
        telescope.slew(TARGET);
        doThrow(new TelescopeFaultException("Fault during exposure")).when(faults).check("exposure");
        assertThrows(TelescopeFaultException.class, () -> telescope.expose(20.0));
        assertEquals(TelescopeMode.FAULT, telescope.mode());
        verify(pacer, never()).pause(20.0);
        assertEquals(TelescopeMode.FAULT, modes(4).get(3));
    }

    @Test
    public void testEveryMoveFailsInFault() {
        telescope.fail();
        assertThrows(TelescopeFaultException.class, () -> telescope.slew(TARGET));
        assertThrows(TelescopeFaultException.class, () -> telescope.expose(20.0));
        TelescopeFaultException e = assertThrows(TelescopeFaultException.class, () -> telescope.park());
        assertEquals("Telescope scope-1 is in FAULT", e.getMessage());
        assertEquals(List.of(TelescopeMode.FAULT), modes(1));
    }

    @Test
    public void testParkSlewsHome() {
        telescope.slew(TARGET);
        telescope.park();
        verify(pacer, times(2)).pause(60.0);
        assertEquals(0.0, mount.azimuth());
        assertEquals(List.of(TelescopeMode.SLEWING, TelescopeMode.TRACKING, TelescopeMode.SLEWING, TelescopeMode.PARKED), modes(4));
    }

    @Test
    public void testFailAndRecover() {
        telescope.fail();
        assertEquals(TelescopeMode.FAULT, telescope.mode());
        telescope.recover();
        assertEquals(TelescopeMode.PARKED, telescope.mode());
        assertEquals(List.of(TelescopeMode.FAULT, TelescopeMode.PARKED), modes(2));
    }

    @Test
    public void testStatusCarriesTheTaskExceptWhenParked() {
        telescope.startTask(TASK);
        telescope.slew(TARGET);
        telescope.park();
        List<TelescopeStatusChanged> statuses = reported(4);
        assertEquals("scope-1", statuses.get(0).telescopeId());
        assertEquals(TASK, statuses.get(0).taskId());
        assertEquals(TASK, statuses.get(2).taskId());
        assertNull(statuses.get(3).taskId());
    }

    @Test
    public void testFinishTaskClearsTheTask() {
        telescope.startTask(TASK);
        telescope.finishTask();
        telescope.slew(TARGET);
        assertNull(reported(2).get(0).taskId());
    }

    @Test
    public void testAccessors() {
        assertSame(mount, telescope.mount());
        assertSame(pacer, telescope.pacer());
        assertSame(faults, telescope.faults());
    }

    @Test
    public void testChangeStatePublishesTheNewMode() {
        telescope.startTask(TASK);
        telescope.changeState(new TrackingState());
        assertEquals(TelescopeMode.TRACKING, telescope.mode());
        TelescopeStatusChanged status = reported(1).get(0);
        assertEquals(TelescopeMode.TRACKING, status.mode());
        assertEquals(TASK, status.taskId());
    }

    @Test
    public void testRecoverWhileParkedDoesNothing() {
        telescope.recover();
        telescope.park();
        assertEquals(TelescopeMode.PARKED, telescope.mode());
        verify(publisher, never()).publish(any(), any());
    }

    @Test
    public void testRecoverWhileTrackingParks() {
        telescope.slew(TARGET);
        telescope.recover();
        assertEquals(TelescopeMode.PARKED, telescope.mode());
    }

    @Test
    public void testUnreachableBrokerDoesNotStopTheTelescope() {
        doThrow(new AmqpConnectException(new RuntimeException("down"))).when(publisher).publish(eq(Routing.TELESCOPE_STATUS), any());
        telescope.slew(TARGET);
        assertEquals(TelescopeMode.TRACKING, telescope.mode());
    }
}
