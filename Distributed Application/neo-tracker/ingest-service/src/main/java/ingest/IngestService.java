package ingest;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class IngestService {

    private static final Logger log = LoggerFactory.getLogger(IngestService.class);

    private final RestTemplate rest;
    private final String neoWsUrl;
    private final String fireballUrl;
    private final String apiKey;
    private final boolean offline;
    private final String assessmentUrl;
    private final Set<String> seen = ConcurrentHashMap.newKeySet();

    public IngestService(RestTemplateBuilder builder, @Value("${ingest.neows-url}") String neoWsUrl,
            @Value("${ingest.fireball-url}") String fireballUrl, @Value("${ingest.api-key}") String apiKey,
            @Value("${ingest.offline}") boolean offline, @Value("${ingest.assessment-url}") String assessmentUrl) {
        this.rest = builder.build();
        this.neoWsUrl = neoWsUrl;
        this.fireballUrl = fireballUrl;
        this.apiKey = apiKey;
        this.offline = offline;
        this.assessmentUrl = assessmentUrl;
    }

    public synchronized int poll(LocalDate from, LocalDate to) {
        List<DetectedObjectDto> objects = new ArrayList<>();
        try {
            objects.addAll(pollNeoWs(from, to));
        } catch (RuntimeException e) {
            log.warn("NeoWs feed failed: {}", e.getMessage());
        }
        try {
            objects.addAll(pollFireballs(from, to));
        } catch (RuntimeException e) {
            log.warn("Fireball feed failed: {}", e.getMessage());
        }
        int sent = 0;
        for (DetectedObjectDto dto : objects) {
            if (seen.add(dto.objectId())) {
                try {
                    rest.postForEntity(assessmentUrl + "/assessments", dto, Void.class);
                    sent++;
                } catch (RuntimeException e) {
                    log.warn("Could not send {} to assessment-service: {}", dto.objectId(), e.getMessage());
                }
            }
        }
        log.info("Poll {} to {}: {} objects, {} new", from, to, objects.size(), sent);
        return sent;
    }

    @Scheduled(fixedDelayString = "${ingest.poll-interval}", initialDelayString = "${ingest.poll-interval}")
    public void pollUpcomingWeek() {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        poll(today, today.plusDays(7));
    }

    @SuppressWarnings("unchecked")
    private List<DetectedObjectDto> pollNeoWs(LocalDate from, LocalDate to) {
        List<Map<String, Object>> bodies = new ArrayList<>();
        if (offline) {
            try {
                bodies.add(new ObjectMapper().readValue(readOffline("offline/neows-feed.json"), Map.class));
            } catch (IOException e) {
                throw new IllegalStateException("Offline NeoWs response is not valid JSON", e);
            }
        } else {
            LocalDate start = from;
            while (!start.isAfter(to)) {
                LocalDate end = start.plusDays(7).isAfter(to) ? to : start.plusDays(7);
                String url = neoWsUrl + "?start_date=" + start + "&end_date=" + end + "&api_key=" + apiKey;
                bodies.add(rest.getForObject(url, Map.class));
                start = end.plusDays(1);
            }
        }
        List<DetectedObjectDto> objects = new ArrayList<>();
        for (Map<String, Object> body : bodies) {
            Map<String, List<Map<String, Object>>> byDate = (Map<String, List<Map<String, Object>>>) body.get("near_earth_objects");
            for (List<Map<String, Object>> day : byDate.values()) {
                for (Map<String, Object> neo : day) {
                    List<Map<String, Object>> approaches = (List<Map<String, Object>>) neo.get("close_approach_data");
                    if (approaches == null || approaches.isEmpty()) {
                        continue;
                    }
                    Map<String, Object> approach = approaches.get(0);
                    Map<String, Object> diameter = (Map<String, Object>) neo.get("estimated_diameter");
                    Map<String, Object> meters = (Map<String, Object>) diameter.get("meters");
                    double min = ((Number) meters.get("estimated_diameter_min")).doubleValue();
                    double max = ((Number) meters.get("estimated_diameter_max")).doubleValue();
                    Map<String, Object> velocity = (Map<String, Object>) approach.get("relative_velocity");
                    Map<String, Object> miss = (Map<String, Object>) approach.get("miss_distance");
                    objects.add(new DetectedObjectDto((String) neo.get("id"), "ASTEROID", (String) neo.get("name"),
                            Instant.ofEpochMilli(((Number) approach.get("epoch_date_close_approach")).longValue()),
                            (min + max) / 2, Double.parseDouble((String) miss.get("kilometers")),
                            Double.parseDouble((String) velocity.get("kilometers_per_second")),
                            Boolean.TRUE.equals(neo.get("is_potentially_hazardous_asteroid")), null));
                }
            }
        }
        return objects;
    }

    @SuppressWarnings("unchecked")
    private List<DetectedObjectDto> pollFireballs(LocalDate from, LocalDate to) {
        Map<String, Object> body;
        if (offline) {
            try {
                body = new ObjectMapper().readValue(readOffline("offline/fireballs.json"), Map.class);
            } catch (IOException e) {
                throw new IllegalStateException("Offline fireball response is not valid JSON", e);
            }
        } else {
            body = rest.getForObject(fireballUrl + "?date-min=" + from + "&date-max=" + to, Map.class);
        }
        List<DetectedObjectDto> objects = new ArrayList<>();
        List<String> fields = (List<String>) body.get("fields");
        List<List<String>> data = (List<List<String>>) body.get("data");
        if (fields == null || data == null) {
            return objects;
        }
        DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        for (List<String> row : data) {
            String date = row.get(fields.indexOf("date"));
            String energy = row.get(fields.indexOf("impact-e"));
            String velocity = row.get(fields.indexOf("vel"));
            objects.add(new DetectedObjectDto("FB-" + date.replaceAll("[^0-9]", ""), "FIREBALL", "Fireball " + date,
                    LocalDateTime.parse(date, format).toInstant(ZoneOffset.UTC), null, null,
                    velocity == null ? null : Double.parseDouble(velocity), false,
                    energy == null ? null : Double.parseDouble(energy)));
        }
        return objects;
    }

    private String readOffline(String resource) {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalStateException("Missing offline resource " + resource);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read offline resource " + resource, e);
        }
    }
}
