package telescope.state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;

import common.events.TelescopeMode;
import telescope.Telescope;
import telescope.hardware.Target;

public class ExposingStateTest {

    ExposingState state = new ExposingState();
    Telescope telescope = mock(Telescope.class);

    @Test
    public void testMode() {
        assertEquals(TelescopeMode.EXPOSING, state.mode());
    }

    @Test
    public void testEveryOperationFailsWhileExposing() {
        assertEquals("Telescope is exposing",
                assertThrows(IllegalStateException.class, () -> state.slew(telescope, new Target("A", 1.0, 20.0))).getMessage());
        assertThrows(IllegalStateException.class, () -> state.expose(telescope, 20.0));
        assertThrows(IllegalStateException.class, () -> state.park(telescope));
        assertThrows(IllegalStateException.class, () -> state.recover(telescope));
        verify(telescope, never()).changeState(any());
    }
}
