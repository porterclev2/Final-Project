package telescope.hardware;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Random;

import org.junit.jupiter.api.Test;

public class FaultInjectorTest {

    Random random = mock(Random.class);

    @Test
    public void testConstructor() {
        assertNotNull(new FaultInjector(0.0, new Random()));
    }

    @Test
    public void testDrawBelowTheRateFaults() {
        when(random.nextDouble()).thenReturn(0.09);
        TelescopeFaultException e = assertThrows(TelescopeFaultException.class, () -> new FaultInjector(0.1, random).check("exposure"));
        assertEquals("Fault during exposure", e.getMessage());
    }

    @Test
    public void testDrawAtOrAboveTheRateDoesNotFault() {
        when(random.nextDouble()).thenReturn(0.1);
        assertDoesNotThrow(() -> new FaultInjector(0.1, random).check("exposure"));
    }

    @Test
    public void testZeroRateNeverFaults() {
        when(random.nextDouble()).thenReturn(0.0);
        assertDoesNotThrow(() -> new FaultInjector(0.0, random).check("exposure"));
    }
}
