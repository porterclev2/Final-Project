package ingest.feed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestTemplate;

import common.events.ObjectKind;

public class FireballFeedAdapterTest {

    static final String URL = "https://fireball.test/fireball.api";
    static final LocalDate FROM = LocalDate.of(2026, 12, 5);
    static final LocalDate TO = LocalDate.of(2026, 12, 12);

    RestTemplate rest = mock(RestTemplate.class);

    @Test
    public void testConstructor() {
        assertNotNull(new FireballFeedAdapter(rest, URL, false));
    }

    @Test
    public void testName() {
        assertEquals("Fireball", new FireballFeedAdapter(rest, URL, false).name());
    }

    @Test
    public void testOfflineReadsRecordedResponse() {
        List<DetectedObject> list = new FireballFeedAdapter(rest, URL, true).detect(FROM, TO);
        Map<String, DetectedObject> objects = list.stream().collect(Collectors.toMap(DetectedObject::objectId, Function.identity()));
        assertEquals(2, objects.size());
        assertEquals(new DetectedObject("FB-20261208031427", ObjectKind.FIREBALL, "Fireball 2026-12-08 03:14:27",
                Instant.parse("2026-12-08T03:14:27Z"), null, null, 18.4, false, 2.1), objects.get("FB-20261208031427"));
        assertNull(objects.get("FB-20261205210755").velocityKps());
        verify(rest, never()).getForObject(anyString(), eq(String.class));
    }

    @Test
    public void testOnlineFindsValuesByFieldName() {
        when(rest.getForObject(URL + "?date-min=2026-12-05&date-max=2026-12-12", String.class)).thenReturn(
                "{\"count\":\"1\",\"fields\":[\"vel\",\"impact-e\",\"date\"],\"data\":[[null,null,\"2026-12-06 01:02:03\"]]}");
        DetectedObject object = new FireballFeedAdapter(rest, URL, false).detect(FROM, TO).get(0);
        assertEquals("FB-20261206010203", object.objectId());
        assertNull(object.velocityKps());
        assertNull(object.impactEnergyKt());
    }

    @Test
    public void testResponseWithoutRowsIsEmpty() {
        when(rest.getForObject(anyString(), eq(String.class))).thenReturn("{\"count\":\"0\"}");
        assertTrue(new FireballFeedAdapter(rest, URL, false).detect(FROM, TO).isEmpty());
    }

    @Test
    public void testInvalidJsonFails() {
        when(rest.getForObject(anyString(), eq(String.class))).thenReturn("not json");
        assertThrows(IllegalStateException.class, () -> new FireballFeedAdapter(rest, URL, false).detect(FROM, TO));
    }
}
