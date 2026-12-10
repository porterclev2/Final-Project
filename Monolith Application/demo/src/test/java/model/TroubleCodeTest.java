package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

public class TroubleCodeTest {

    TroubleCode code = new TroubleCode("P0301", "Cylinder 1 misfire detected");

    @Test
    public void testCode() {
        assertEquals("P0301", code.code());
    }

    @Test
    public void testDescription() {
        assertEquals("Cylinder 1 misfire detected", code.description());
    }

    @Test
    public void testEquals() {
        assertEquals(new TroubleCode("P0301", "Cylinder 1 misfire detected"), code);
        assertNotEquals(new TroubleCode("P0302", "Cylinder 1 misfire detected"), code);
    }

    @Test
    public void testHashCode() {
        assertEquals(new TroubleCode("P0301", "Cylinder 1 misfire detected").hashCode(), code.hashCode());
    }

    @Test
    public void testToString() {
        assertEquals("TroubleCode[code=P0301, description=Cylinder 1 misfire detected]", code.toString());
    }
}
