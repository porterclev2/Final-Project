package watch;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class NotFoundExceptionTest {

    @Test
    public void testConstructor() {
        assertEquals("No object with id 1", new NotFoundException("No object with id 1").getMessage());
    }
}
