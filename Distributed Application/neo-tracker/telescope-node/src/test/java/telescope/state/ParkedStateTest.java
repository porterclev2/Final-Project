package telescope.state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

import common.events.TelescopeMode;
import telescope.Telescope;
import telescope.hardware.Mount;
import telescope.hardware.Pacer;
import telescope.hardware.Target;

public class ParkedStateTest {

    ParkedState state = new ParkedState();
    Telescope telescope = mock(Telescope.class);
    Pacer pacer = mock(Pacer.class);

    @Test
    public void testMode() {
        assertEquals(TelescopeMode.PARKED, state.mode());
    }

    @Test
    public void testSlewGoesThroughSlewingToTracking() {
        when(telescope.mount()).thenReturn(new Mount(2.0));
        when(telescope.pacer()).thenReturn(pacer);
        state.slew(telescope, new Target("A", 120.0, 45.0));
        ArgumentCaptor<TelescopeState> captor = ArgumentCaptor.forClass(TelescopeState.class);
        InOrder order = inOrder(telescope, pacer);
        order.verify(telescope).changeState(captor.capture());
        order.verify(pacer).pause(60.0);
        order.verify(telescope).changeState(captor.capture());
        assertInstanceOf(SlewingState.class, captor.getAllValues().get(0));
        assertInstanceOf(TrackingState.class, captor.getAllValues().get(1));
    }

    @Test
    public void testExposeFails() {
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> state.expose(telescope, 20.0));
        assertEquals("Not tracking a target", e.getMessage());
    }

    @Test
    public void testParkAndRecoverDoNothing() {
        state.park(telescope);
        state.recover(telescope);
        verify(telescope, never()).changeState(any());
    }
}
