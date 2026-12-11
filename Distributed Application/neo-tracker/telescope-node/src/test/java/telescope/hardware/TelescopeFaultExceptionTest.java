package telescope.hardware;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class TelescopeFaultExceptionTest {

    @Test
    public void testConstructor() {
        assertEquals("Fault during exposure", new TelescopeFaultException("Fault during exposure").getMessage());
    }
}
