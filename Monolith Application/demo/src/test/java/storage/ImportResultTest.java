package storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import model.Session;

public class ImportResultTest {

    Session session = new Session("trip", Instant.ofEpochMilli(0));
    ImportResult result = new ImportResult(session, 3);

    @Test
    public void testSession() {
        assertSame(session, result.session());
    }

    @Test
    public void testSkippedRows() {
        assertEquals(3, result.skippedRows());
    }

    @Test
    public void testEquals() {
        assertEquals(new ImportResult(session, 3), result);
        assertNotEquals(new ImportResult(session, 4), result);
    }

    @Test
    public void testHashCode() {
        assertEquals(new ImportResult(session, 3).hashCode(), result.hashCode());
    }

    @Test
    public void testToString() {
        assertEquals("ImportResult[session=trip (0 readings), skippedRows=3]", result.toString());
    }
}
