package telescope.state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import common.events.TelescopeMode;
import telescope.Telescope;
import telescope.hardware.Target;
import telescope.hardware.TelescopeFaultException;

public class FaultStateTest {

    FaultState state = new FaultState();
    Telescope telescope = mock(Telescope.class);

    @Test
    public void testMode() {
        assertEquals(TelescopeMode.FAULT, state.mode());
    }

    @Test
    public void testEveryMoveFails() {
        when(telescope.id()).thenReturn("scope-1");
        assertEquals("Telescope scope-1 is in FAULT",
                assertThrows(TelescopeFaultException.class, () -> state.slew(telescope, new Target("A", 1.0, 20.0))).getMessage());
        assertThrows(TelescopeFaultException.class, () -> state.expose(telescope, 20.0));
        assertThrows(TelescopeFaultException.class, () -> state.park(telescope));
        verify(telescope, never()).changeState(any());
    }

    @Test
    public void testRecoverParks() {
        state.recover(telescope);
        ArgumentCaptor<TelescopeState> captor = ArgumentCaptor.forClass(TelescopeState.class);
        verify(telescope).changeState(captor.capture());
        assertInstanceOf(ParkedState.class, captor.getValue());
    }
}
