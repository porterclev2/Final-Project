package telescope.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;

import telescope.Telescope;

public class ExposeCommandTest {

    ExposeCommand command = new ExposeCommand(20.0, 2);

    @Test
    public void testExecuteExposes() {
        Telescope telescope = mock(Telescope.class);
        command.execute(telescope);
        verify(telescope).expose(20.0);
    }

    @Test
    public void testDescribe() {
        assertEquals("Expose 2 for 20.0 s", command.describe());
    }
}
