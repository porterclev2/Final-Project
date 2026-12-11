package common.events;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class ObjectKindTest {

    @Test
    public void testValues() {
        assertArrayEquals(new ObjectKind[] {ObjectKind.ASTEROID, ObjectKind.FIREBALL}, ObjectKind.values());
    }

    @Test
    public void testValueOf() {
        assertEquals(ObjectKind.ASTEROID, ObjectKind.valueOf("ASTEROID"));
    }
}
