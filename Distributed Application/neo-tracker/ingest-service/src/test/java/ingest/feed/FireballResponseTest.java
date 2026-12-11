package ingest.feed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

public class FireballResponseTest {

    FireballResponse dto = new FireballResponse(List.of("date", "impact-e"), List.of(List.of("2026-12-08 03:14:27", "2.1")));

    @Test
    public void testAccessors() {
        assertEquals(List.of("date", "impact-e"), dto.fields());
        assertEquals(List.of(List.of("2026-12-08 03:14:27", "2.1")), dto.data());
    }

    @Test
    public void testEquals() {
        assertEquals(new FireballResponse(List.of("date", "impact-e"), List.of(List.of("2026-12-08 03:14:27", "2.1"))), dto);
        assertNotEquals(new FireballResponse(null, List.of(List.of("2026-12-08 03:14:27", "2.1"))), dto);
    }

    @Test
    public void testToString() {
        assertEquals("FireballResponse[fields=[date, impact-e], data=[[2026-12-08 03:14:27, 2.1]]]", dto.toString());
    }
}
