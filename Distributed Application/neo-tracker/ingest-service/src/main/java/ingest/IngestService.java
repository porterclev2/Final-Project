package ingest;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import common.messaging.EventPublisher;
import common.messaging.Routing;
import ingest.feed.DetectedObject;
import ingest.feed.DetectionFeed;

@Service
public class IngestService {

    private static final Logger log = LoggerFactory.getLogger(IngestService.class);

    private final List<DetectionFeed> feeds;
    private final EventPublisher publisher;
    private final Set<String> seen = ConcurrentHashMap.newKeySet();

    public IngestService(List<DetectionFeed> feeds, EventPublisher publisher) {
        this.feeds = feeds;
        this.publisher = publisher;
    }

    public synchronized int poll(UUID pollId, LocalDate from, LocalDate to) {
        List<DetectedObject> objects = new ArrayList<>();
        for (DetectionFeed feed : feeds) {
            try {
                objects.addAll(feed.detect(from, to));
            } catch (RuntimeException e) {
                log.warn("{} feed failed: {}", feed.name(), e.getMessage());
            }
        }
        int sent = 0;
        for (DetectedObject object : objects) {
            if (seen.add(object.objectId())) {
                publisher.publish(Routing.OBJECT_DETECTED, object.toEvent());
                sent++;
            }
        }
        log.info("Poll {} for {} to {}: {} objects, {} new", pollId, from, to, objects.size(), sent);
        return sent;
    }

    @Scheduled(fixedDelayString = "${ingest.poll-interval}", initialDelayString = "${ingest.poll-interval}")
    public void pollUpcomingWeek() {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        poll(UUID.randomUUID(), today, today.plusDays(7));
    }
}
