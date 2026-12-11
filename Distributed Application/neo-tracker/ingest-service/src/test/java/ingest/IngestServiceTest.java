package ingest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.InputStream;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;

import common.events.ObjectDetected;
import common.events.ObjectKind;
import common.messaging.EventPublisher;
import common.messaging.Routing;

public class IngestServiceTest {

    static final String NEOWS = "https://neows.test/feed";
    static final String FIREBALL = "https://fireball.test/fireball.api";
    static final UUID POLL = UUID.fromString("00000000-0000-0000-0000-000000000001");
    static final LocalDate FROM = LocalDate.of(2026, 12, 10);
    static final LocalDate TO = LocalDate.of(2026, 12, 17);

    RestTemplate rest = mock(RestTemplate.class);
    EventPublisher publisher = mock(EventPublisher.class);

    IngestService service(boolean offline) {
        RestTemplateBuilder builder = mock(RestTemplateBuilder.class);
        when(builder.build()).thenReturn(rest);
        return new IngestService(builder, NEOWS, FIREBALL, "KEY", offline, publisher);
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> json(String resource) throws Exception {
        try (InputStream in = IngestServiceTest.class.getClassLoader().getResourceAsStream(resource)) {
            return new ObjectMapper().readValue(in, Map.class);
        }
    }

    Map<String, ObjectDetected> sentObjects(int count) {
        ArgumentCaptor<ObjectDetected> captor = ArgumentCaptor.forClass(ObjectDetected.class);
        verify(publisher, times(count)).publish(eq(Routing.OBJECT_DETECTED), captor.capture());
        return captor.getAllValues().stream().collect(Collectors.toMap(ObjectDetected::objectId, Function.identity()));
    }

    static ObjectDetected withIds(ObjectDetected template, ObjectDetected actual) {
        return new ObjectDetected(actual.eventId(), actual.occurredAt(), template.objectId(), template.kind(), template.name(),
                template.approachTime(), template.diameterMeters(), template.missDistanceKm(), template.velocityKps(),
                template.hazardous(), template.impactEnergyKt());
    }

    @Test
    public void testConstructor() {
        assertNotNull(service(true));
    }

    @Test
    public void testOfflinePollSendsEveryObject() {
        assertEquals(7, service(true).poll(POLL, FROM, TO));
        Map<String, ObjectDetected> sent = sentObjects(7);
        ObjectDetected asteroid = sent.get("3901001");
        assertEquals(withIds(ObjectDetected.of("3901001", ObjectKind.ASTEROID, "(2026 XA1)", Instant.parse("2026-12-11T06:42:00Z"),
                97.25, 312455.1, 14.2, false, null), asteroid), asteroid);
        assertTrue(sent.get("3901002").hazardous());
        ObjectDetected fireball = sent.get("FB-20261208031427");
        assertEquals(withIds(ObjectDetected.of("FB-20261208031427", ObjectKind.FIREBALL, "Fireball 2026-12-08 03:14:27",
                Instant.parse("2026-12-08T03:14:27Z"), null, null, 18.4, false, 2.1), fireball), fireball);
        assertNull(sent.get("FB-20261205210755").velocityKps());
        verify(rest, never()).getForObject(anyString(), eq(Map.class));
    }

    @Test
    public void testOnlinePollCallsBothFeeds() throws Exception {
        when(rest.getForObject(contains(NEOWS), eq(Map.class))).thenReturn(json("offline/neows-feed.json"));
        when(rest.getForObject(contains(FIREBALL), eq(Map.class))).thenReturn(json("offline/fireballs.json"));
        assertEquals(7, service(false).poll(POLL, FROM, TO));
        verify(rest).getForObject(NEOWS + "?start_date=2026-12-10&end_date=2026-12-17&api_key=KEY", Map.class);
        verify(rest).getForObject(FIREBALL + "?date-min=2026-12-10&date-max=2026-12-17", Map.class);
    }

    @Test
    public void testOnlinePollSplitsRangesLongerThanSevenDays() throws Exception {
        when(rest.getForObject(contains(NEOWS), eq(Map.class))).thenReturn(json("offline/neows-feed.json"));
        when(rest.getForObject(contains(FIREBALL), eq(Map.class))).thenReturn(Map.of("count", "0"));
        service(false).poll(POLL, FROM, LocalDate.of(2026, 12, 24));
        verify(rest).getForObject(NEOWS + "?start_date=2026-12-10&end_date=2026-12-17&api_key=KEY", Map.class);
        verify(rest).getForObject(NEOWS + "?start_date=2026-12-18&end_date=2026-12-24&api_key=KEY", Map.class);
    }

    @Test
    public void testPollSkipsObjectsAlreadySeen() {
        IngestService service = service(true);
        service.poll(POLL, FROM, TO);
        assertEquals(0, service.poll(POLL, FROM, TO));
        sentObjects(7);
    }

    @Test
    public void testFailedFeedDoesNotStopTheOther() throws Exception {
        when(rest.getForObject(contains(NEOWS), eq(Map.class))).thenThrow(new ResourceAccessException("NeoWs is down"));
        when(rest.getForObject(contains(FIREBALL), eq(Map.class))).thenReturn(json("offline/fireballs.json"));
        assertEquals(2, service(false).poll(POLL, FROM, TO));
        assertEquals(2, sentObjects(2).size());
    }

    @Test
    public void testFailedPublishPropagates() {
        doThrow(new IllegalStateException("broker is down")).when(publisher).publish(eq(Routing.OBJECT_DETECTED), any());
        assertThrows(IllegalStateException.class, () -> service(true).poll(POLL, FROM, TO));
    }

    @Test
    public void testPollUpcomingWeek() {
        when(rest.getForObject(anyString(), eq(Map.class))).thenReturn(Map.of("near_earth_objects", Map.of()));
        service(false).pollUpcomingWeek();
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        verify(rest).getForObject(NEOWS + "?start_date=" + today + "&end_date=" + today.plusDays(7) + "&api_key=KEY", Map.class);
        verify(rest).getForObject(FIREBALL + "?date-min=" + today + "&date-max=" + today.plusDays(7), Map.class);
    }

    @Test
    public void testAsteroidWithoutApproachesIsSkipped() {
        Map<String, Object> neo = Map.of("id", "1", "name", "(none)", "close_approach_data", List.of());
        when(rest.getForObject(contains(NEOWS), eq(Map.class))).thenReturn(Map.of("near_earth_objects", Map.of("2026-12-10", List.of(neo))));
        when(rest.getForObject(contains(FIREBALL), eq(Map.class))).thenReturn(Map.of("count", "0"));
        assertEquals(0, service(false).poll(POLL, FROM, TO));
    }
}
