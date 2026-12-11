package ingest.feed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import common.events.ObjectKind;
import ingest.client.FeedClient;
import ingest.client.FeedUnavailableException;

public class NeoWsFeedAdapterTest {

    static final String URL = "https://neows.test/feed";
    static final LocalDate FROM = LocalDate.of(2026, 12, 10);
    static final LocalDate TO = LocalDate.of(2026, 12, 17);

    FeedClient client = mock(FeedClient.class);
    NeoWsFeedAdapter adapter = new NeoWsFeedAdapter(client, URL, "KEY");

    static String recorded() throws Exception {
        try (InputStream in = NeoWsFeedAdapterTest.class.getClassLoader().getResourceAsStream("offline/neows-feed.json")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Test
    public void testConstructor() {
        assertNotNull(new NeoWsFeedAdapter(client, URL, "KEY"));
    }

    @Test
    public void testName() {
        assertEquals("NeoWs", adapter.name());
    }

    @Test
    public void testDetectMapsRecordedResponse() throws Exception {
        when(client.get(any())).thenReturn(recorded());
        Map<String, DetectedObject> objects = adapter.detect(FROM, TO).stream()
                .collect(Collectors.toMap(DetectedObject::objectId, Function.identity()));
        assertEquals(5, objects.size());
        assertEquals(new DetectedObject("3901001", ObjectKind.ASTEROID, "(2026 XA1)", Instant.parse("2026-12-11T06:42:00Z"), 97.25,
                312455.1, 14.2, false, null), objects.get("3901001"));
        assertTrue(objects.get("3901002").hazardous());
        verify(client).get(URI.create(URL + "?start_date=2026-12-10&end_date=2026-12-17&api_key=KEY"));
    }

    @Test
    public void testDetectSplitsRangesLongerThanSevenDays() {
        when(client.get(any())).thenReturn("{\"near_earth_objects\":{}}");
        adapter.detect(FROM, LocalDate.of(2026, 12, 24));
        verify(client).get(URI.create(URL + "?start_date=2026-12-10&end_date=2026-12-17&api_key=KEY"));
        verify(client).get(URI.create(URL + "?start_date=2026-12-18&end_date=2026-12-24&api_key=KEY"));
    }

    @Test
    public void testAsteroidWithoutApproachesIsSkipped() {
        when(client.get(any())).thenReturn(
                "{\"near_earth_objects\":{\"2026-12-10\":[{\"id\":\"1\",\"name\":\"(none)\",\"close_approach_data\":[]}]}}");
        assertTrue(adapter.detect(FROM, TO).isEmpty());
    }

    @Test
    public void testResponseWithoutObjectsIsEmpty() {
        when(client.get(any())).thenReturn("{\"element_count\":0}");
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
