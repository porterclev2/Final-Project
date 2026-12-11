package ingest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import common.events.ObjectDetected;
import common.events.ObjectKind;
import common.messaging.EventPublisher;
import common.messaging.Routing;
import ingest.feed.DetectedObject;
import ingest.feed.DetectionFeed;

public class IngestServiceTest {

    static final UUID POLL = UUID.fromString("00000000-0000-0000-0000-000000000001");
    static final LocalDate FROM = LocalDate.of(2026, 12, 10);
    static final LocalDate TO = LocalDate.of(2026, 12, 17);

    DetectionFeed asteroids = mock(DetectionFeed.class);
    DetectionFeed fireballs = mock(DetectionFeed.class);
    EventPublisher publisher = mock(EventPublisher.class);
    IngestService service = new IngestService(List.of(asteroids, fireballs), publisher);

    static DetectedObject object(String id, ObjectKind kind) {
        return new DetectedObject(id, kind, "(" + id + ")", Instant.EPOCH, null, null, null, false, null);
    }

    List<ObjectDetected> published(int count) {
        ArgumentCaptor<ObjectDetected> captor = ArgumentCaptor.forClass(ObjectDetected.class);
        verify(publisher, times(count)).publish(eq(Routing.OBJECT_DETECTED), captor.capture());
        return captor.getAllValues();
    }

    @Test
    public void testConstructor() {
        assertNotNull(new IngestService(List.of(), publisher));
    }

    @Test
    public void testPollPublishesEveryFeedsObjects() {
        when(asteroids.detect(FROM, TO)).thenReturn(List.of(object("3901001", ObjectKind.ASTEROID)));
        when(fireballs.detect(FROM, TO)).thenReturn(List.of(object("FB-1", ObjectKind.FIREBALL)));
        assertEquals(2, service.poll(POLL, FROM, TO));
        List<ObjectDetected> events = published(2);
        assertEquals("3901001", events.get(0).objectId());
        assertEquals(ObjectKind.FIREBALL, events.get(1).kind());
    }

    @Test
    public void testPollSkipsObjectsAlreadySeen() {
        when(asteroids.detect(FROM, TO)).thenReturn(List.of(object("3901001", ObjectKind.ASTEROID), object("3901001", ObjectKind.ASTEROID)));
        when(fireballs.detect(FROM, TO)).thenReturn(List.of());
        assertEquals(1, service.poll(POLL, FROM, TO));
        assertEquals(0, service.poll(POLL, FROM, TO));
        published(1);
    }

    @Test
    public void testFailedFeedDoesNotStopTheOther() {
        when(asteroids.detect(FROM, TO)).thenThrow(new IllegalStateException("NeoWs is down"));
        when(asteroids.name()).thenReturn("NeoWs");
        when(fireballs.detect(FROM, TO)).thenReturn(List.of(object("FB-1", ObjectKind.FIREBALL)));
        assertEquals(1, service.poll(POLL, FROM, TO));
        published(1);
    }

    @Test
    public void testFailedPublishPropagates() {
        when(asteroids.detect(FROM, TO)).thenReturn(List.of(object("3901001", ObjectKind.ASTEROID)));
        doThrow(new IllegalStateException("broker is down")).when(publisher).publish(eq(Routing.OBJECT_DETECTED), any());
        assertThrows(IllegalStateException.class, () -> service.poll(POLL, FROM, TO));
    }

    @Test
    public void testPollUpcomingWeek() {
        service.pollUpcomingWeek();
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        verify(asteroids).detect(today, today.plusDays(7));
        verify(fireballs).detect(today, today.plusDays(7));
    }
}
