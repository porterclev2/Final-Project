package ingest.feed;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import common.events.ObjectKind;

public class FireballFeedAdapter implements DetectionFeed {

    private final RestTemplate rest;
    private final String baseUrl;
    private final boolean offline;

    public FireballFeedAdapter(RestTemplate rest, String baseUrl, boolean offline) {
        this.rest = rest;
        this.baseUrl = baseUrl;
        this.offline = offline;
    }

    @Override
    public String name() {
        return "Fireball";
    }

    @Override
    public List<DetectedObject> detect(LocalDate from, LocalDate to) {
        FireballResponse response;
        try {
            response = new ObjectMapper().readValue(fetch(baseUrl + "?date-min=" + from + "&date-max=" + to), FireballResponse.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("The Fireball API returned invalid JSON", e);
        }
        List<DetectedObject> objects = new ArrayList<>();
        if (response.fields() == null || response.data() == null) {
            return objects;
        }
        for (List<String> row : response.data()) {
            objects.add(toDetectedObject(response.fields(), row));
        }
        return objects;
    }

    private String fetch(String url) {
        if (offline) {
            try (InputStream in = getClass().getClassLoader().getResourceAsStream("offline/fireballs.json")) {
                if (in == null) {
                    throw new IllegalStateException("Missing offline resource offline/fireballs.json");
                }
                return new String(in.readAllBytes(), StandardCharsets.UTF_8);
            } catch (IOException e) {
                throw new IllegalStateException("Could not read offline resource offline/fireballs.json", e);
            }
        }
        return rest.getForObject(url, String.class);
    }

    private DetectedObject toDetectedObject(List<String> fields, List<String> row) {
        String date = row.get(fields.indexOf("date"));
        String energy = row.get(fields.indexOf("impact-e"));
        String velocity = row.get(fields.indexOf("vel"));
        return new DetectedObject("FB-" + date.replaceAll("[^0-9]", ""), ObjectKind.FIREBALL, "Fireball " + date,
                LocalDateTime.parse(date, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")).toInstant(ZoneOffset.UTC), null, null,
                velocity == null ? null : Double.parseDouble(velocity), false, energy == null ? null : Double.parseDouble(energy));
    }
}
