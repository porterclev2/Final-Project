package telescope.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;

import telescope.Telescope;

public class ParkCommandTest {

    ParkCommand command = new ParkCommand();

    @Test
    public void testExecuteParks() {
        Telescope telescope = mock(Telescope.class);
        command.execute(telescope);
        verify(telescope).park();
    }

    @Test
    public void testDescribe() {
        assertEquals("Park", command.describe());
    }
}
