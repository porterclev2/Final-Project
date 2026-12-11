package telescope.hardware;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class ScaledPacerTest {

    @Test
    public void testZeroScaleDoesNotSleep() {
        long start = System.nanoTime();
        new ScaledPacer(0.0).pause(100);
        assertTrue(System.nanoTime() - start < 50_000_000L);
    }

    @Test
    public void testPauseSleepsScaledTime() {
        long start = System.nanoTime();
        new ScaledPacer(0.01).pause(10);
        assertTrue(System.nanoTime() - start >= 100_000_000L);
    }

    @Test
    public void testInterruptKeepsTheFlag() {
        Thread.currentThread().interrupt();
        new ScaledPacer(1.0).pause(10);
        assertTrue(Thread.interrupted());
    }
}
