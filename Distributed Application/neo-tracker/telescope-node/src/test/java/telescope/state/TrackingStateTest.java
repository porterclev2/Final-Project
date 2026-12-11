package telescope.state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

import common.events.TelescopeMode;
import telescope.Telescope;
import telescope.hardware.FaultInjector;
import telescope.hardware.Mount;
import telescope.hardware.Pacer;
import telescope.hardware.Target;
import telescope.hardware.TelescopeFaultException;

public class TrackingStateTest {

    TrackingState state = new TrackingState();
    Telescope telescope = mock(Telescope.class);
    Mount mount = new Mount(2.0);
    Pacer pacer = mock(Pacer.class);
    FaultInjector faults = mock(FaultInjector.class);

    @BeforeEach
    public void wire() {
        when(telescope.mount()).thenReturn(mount);
        when(telescope.pacer()).thenReturn(pacer);
        when(telescope.faults()).thenReturn(faults);
    }

    List<TelescopeState> changes(int count) {
        ArgumentCaptor<TelescopeState> captor = ArgumentCaptor.forClass(TelescopeState.class);
        verify(telescope, times(count)).changeState(captor.capture());
        return captor.getAllValues();
    }

    @Test
    public void testMode() {
        assertEquals(TelescopeMode.TRACKING, state.mode());
    }

    @Test
    public void testSlewGoesThroughSlewingToTracking() {
        state.slew(telescope, new Target("A", 120.0, 45.0));
        verify(pacer).pause(60.0);
        List<TelescopeState> changes = changes(2);
        assertInstanceOf(SlewingState.class, changes.get(0));
        assertInstanceOf(TrackingState.class, changes.get(1));
    }

    @Test
    public void testExposeGoesThroughExposingToTracking() {
        state.expose(telescope, 20.0);
        InOrder order = inOrder(faults, pacer);
        order.verify(faults).check("exposure");
        order.verify(pacer).pause(20.0);
        List<TelescopeState> changes = changes(2);
        assertInstanceOf(ExposingState.class, changes.get(0));
        assertInstanceOf(TrackingState.class, changes.get(1));
    }

    @Test
    public void testFaultDuringExposureChangesToFault() {
        doThrow(new TelescopeFaultException("Fault during exposure")).when(faults).check("exposure");
        assertThrows(TelescopeFaultException.class, () -> state.expose(telescope, 20.0));
        verify(pacer, never()).pause(20.0);
        List<TelescopeState> changes = changes(2);
        assertInstanceOf(ExposingState.class, changes.get(0));
        assertInstanceOf(FaultState.class, changes.get(1));
    }

    @Test
    public void testParkSlewsHome() {
        mount.slewTo(new Target("A", 120.0, 45.0));
        state.park(telescope);
        verify(pacer).pause(60.0);
        assertEquals(0.0, mount.azimuth());
        List<TelescopeState> changes = changes(2);
        assertInstanceOf(SlewingState.class, changes.get(0));
        assertInstanceOf(ParkedState.class, changes.get(1));
    }

    @Test
    public void testRecoverParks() {
        state.recover(telescope);
        assertInstanceOf(ParkedState.class, changes(1).get(0));
        verify(pacer, never()).pause(anyDouble());
    }
}
