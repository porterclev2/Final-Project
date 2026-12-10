package storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.io.IOException;

import org.junit.jupiter.api.Test;

public class InvalidFileExceptionTest {

    InvalidFileException exception = new InvalidFileException("Missing column: timestamp");

    @Test
    public void testGetMessage() {
        assertEquals("Missing column: timestamp", exception.getMessage());
    }

    @Test
    public void testIsIOException() {
        assertInstanceOf(IOException.class, exception);
    }
}
