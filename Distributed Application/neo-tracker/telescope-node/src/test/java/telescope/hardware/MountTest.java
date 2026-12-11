package telescope.hardware;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class MountTest {

    Mount mount = new Mount(2.0);

    @Test
    public void testConstructorStartsAtHome() {
        assertEquals(0.0, mount.azimuth());
        assertEquals(0.0, mount.altitude());
    }

    @Test
    public void testSlewToReturnsTheLargerAxisOverTheRate() {
        assertEquals(60.0, mount.slewTo(new Target("A", 120.0, 45.0)));
        assertEquals(120.0, mount.azimuth());
        assertEquals(45.0, mount.altitude());
        assertEquals(25.0, mount.slewTo(new Target("B", 100.0, 95.0)));
    }

    @Test
    public void testHomeReturnsToZero() {
        mount.slewTo(new Target("A", 120.0, 45.0));
        assertEquals(60.0, mount.home());
        assertEquals(0.0, mount.azimuth());
        assertEquals(0.0, mount.altitude());
        assertEquals(0.0, mount.home());
    }
}
