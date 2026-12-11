package common.events;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class TelescopeModeTest {

    @Test
    public void testValues() {
        assertArrayEquals(new TelescopeMode[] {TelescopeMode.PARKED, TelescopeMode.SLEWING, TelescopeMode.TRACKING, TelescopeMode.EXPOSING, TelescopeMode.FAULT}, TelescopeMode.values());
    }

    @Test
    public void testValueOf() {
        assertEquals(TelescopeMode.PARKED, TelescopeMode.valueOf("PARKED"));
    }
}
