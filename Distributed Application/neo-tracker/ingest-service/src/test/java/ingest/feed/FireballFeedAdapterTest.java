package ingest.feed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import common.events.ObjectKind;
import ingest.client.FeedClient;
import ingest.client.FeedUnavailableException;

public class FireballFeedAdapterTest {

    static final String URL = "https://fireball.test/fireball.api";
    static final URI QUERY = URI.create(URL + "?date-min=2026-12-05&date-max=2026-12-12");
    static final LocalDate FROM = LocalDate.of(2026, 12, 5);
    static final LocalDate TO = LocalDate.of(2026, 12, 12);

    FeedClient client = mock(FeedClient.class);
    FireballFeedAdapter adapter = new FireballFeedAdapter(client, URL);

    static String recorded() throws Exception {
        try (InputStream in = FireballFeedAdapterTest.class.getClassLoader().getResourceAsStream("offline/fireballs.json")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Test
    public void testConstructor() {
        assertNotNull(new FireballFeedAdapter(client, URL));
    }

    @Test
    public void testName() {
        assertEquals("Fireball", adapter.name());
    }

    @Test
    public void testDetectMapsRecordedResponse() throws Exception {
        when(client.get(QUERY)).thenReturn(recorded());
        Map<String, DetectedObject> objects = adapter.detect(FROM, TO).stream()
                .collect(Collectors.toMap(DetectedObject::objectId, Function.identity()));
        assertEquals(2, objects.size());
        assertEquals(new DetectedObject("FB-20261208031427", ObjectKind.FIREBALL, "Fireball 2026-12-08 03:14:27",
                Instant.parse("2026-12-08T03:14:27Z"), null, null, 18.4, false, 2.1), objects.get("FB-20261208031427"));
        assertNull(objects.get("FB-20261205210755").velocityKps());
    }

    @Test
    public void testDetectFindsValuesByFieldName() {
        when(client.get(QUERY)).thenReturn(
                "{\"count\":\"1\",\"fields\":[\"vel\",\"impact-e\",\"date\"],\"data\":[[null,null,\"2026-12-06 01:02:03\"]]}");
        DetectedObject object = adapter.detect(FROM, TO).get(0);
        assertEquals("FB-20261206010203", object.objectId());
        assertNull(object.velocityKps());
        assertNull(object.impactEnergyKt());
    }

    @Test
    public void testResponseWithoutRowsIsEmpty() {
        when(client.get(any())).thenReturn("{\"count\":\"0\"}");
        assertTrue(adapter.detect(FROM, TO).isEmpty());
    }

    @Test
    public void testInvalidJsonFails() {
        when(client.get(any())).thenReturn("not json");
        assertThrows(IllegalStateException.class, () -> adapter.detect(FROM, TO));
    }

    @Test
    public void testClientFailurePropagates() {
        when(client.get(any())).thenThrow(new FeedUnavailableException("down"));
        assertThrows(FeedUnavailableException.class, () -> adapter.detect(FROM, TO));
    }
}
