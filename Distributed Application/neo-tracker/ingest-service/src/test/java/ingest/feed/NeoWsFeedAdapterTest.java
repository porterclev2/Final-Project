package ingest.feed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestTemplate;

import common.events.ObjectKind;

public class NeoWsFeedAdapterTest {

    static final String URL = "https://neows.test/feed";
    static final LocalDate FROM = LocalDate.of(2026, 12, 10);
    static final LocalDate TO = LocalDate.of(2026, 12, 17);

    RestTemplate rest = mock(RestTemplate.class);

    static String recorded() throws Exception {
        try (InputStream in = NeoWsFeedAdapterTest.class.getClassLoader().getResourceAsStream("offline/neows-feed.json")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    static Map<String, DetectedObject> byId(List<DetectedObject> objects) {
        return objects.stream().collect(Collectors.toMap(DetectedObject::objectId, Function.identity()));
    }

    @Test
    public void testConstructor() {
        assertNotNull(new NeoWsFeedAdapter(rest, URL, "KEY", false));
    }

    @Test
    public void testName() {
        assertEquals("NeoWs", new NeoWsFeedAdapter(rest, URL, "KEY", false).name());
    }

    @Test
    public void testOfflineReadsRecordedResponse() {
        Map<String, DetectedObject> objects = byId(new NeoWsFeedAdapter(rest, URL, "KEY", true).detect(FROM, TO));
        assertEquals(5, objects.size());
        assertEquals(new DetectedObject("3901001", ObjectKind.ASTEROID, "(2026 XA1)", Instant.parse("2026-12-11T06:42:00Z"), 97.25,
                312455.1, 14.2, false, null), objects.get("3901001"));
        assertTrue(objects.get("3901002").hazardous());
        verify(rest, never()).getForObject(anyString(), eq(String.class));
    }

    @Test
    public void testOnlineCallsNeoWs() throws Exception {
        when(rest.getForObject(anyString(), eq(String.class))).thenReturn(recorded());
        assertEquals(5, new NeoWsFeedAdapter(rest, URL, "KEY", false).detect(FROM, TO).size());
        verify(rest).getForObject(URL + "?start_date=2026-12-10&end_date=2026-12-17&api_key=KEY", String.class);
    }

    @Test
    public void testOnlineSplitsRangesLongerThanSevenDays() throws Exception {
        when(rest.getForObject(anyString(), eq(String.class))).thenReturn("{\"near_earth_objects\":{}}");
        new NeoWsFeedAdapter(rest, URL, "KEY", false).detect(FROM, LocalDate.of(2026, 12, 24));
        verify(rest).getForObject(URL + "?start_date=2026-12-10&end_date=2026-12-17&api_key=KEY", String.class);
        verify(rest).getForObject(URL + "?start_date=2026-12-18&end_date=2026-12-24&api_key=KEY", String.class);
    }

    @Test
    public void testAsteroidWithoutApproachesIsSkipped() {
        when(rest.getForObject(anyString(), eq(String.class))).thenReturn(
                "{\"near_earth_objects\":{\"2026-12-10\":[{\"id\":\"1\",\"name\":\"(none)\",\"close_approach_data\":[]}]}}");
        assertTrue(new NeoWsFeedAdapter(rest, URL, "KEY", false).detect(FROM, TO).isEmpty());
    }

    @Test
    public void testResponseWithoutObjectsIsEmpty() {
        when(rest.getForObject(anyString(), eq(String.class))).thenReturn("{\"element_count\":0}");
        assertTrue(new NeoWsFeedAdapter(rest, URL, "KEY", false).detect(FROM, TO).isEmpty());
    }

    @Test
    public void testInvalidJsonFails() {
        when(rest.getForObject(anyString(), eq(String.class))).thenReturn("not json");
        assertThrows(IllegalStateException.class, () -> new NeoWsFeedAdapter(rest, URL, "KEY", false).detect(FROM, TO));
    }
}
