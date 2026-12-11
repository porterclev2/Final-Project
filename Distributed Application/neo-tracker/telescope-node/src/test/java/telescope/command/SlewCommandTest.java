package telescope.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;

import telescope.Telescope;
import telescope.hardware.Target;

public class SlewCommandTest {

    Target target = new Target("(2026 XA1)", 120.0, 45.0);
    SlewCommand command = new SlewCommand(target);

    @Test
    public void testExecuteSlews() {
        Telescope telescope = mock(Telescope.class);
        command.execute(telescope);
        verify(telescope).slew(target);
    }

    @Test
    public void testDescribe() {
        assertEquals("Slew to (2026 XA1) at azimuth 120.0, altitude 45.0", command.describe());
    }
}
