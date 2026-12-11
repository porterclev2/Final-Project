package ingest.feed;

import java.net.URI;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import common.events.ObjectKind;
import ingest.client.FeedClient;

public class FireballFeedAdapter implements DetectionFeed {

    private final FeedClient client;
    private final String baseUrl;

    public FireballFeedAdapter(FeedClient client, String baseUrl) {
        this.client = client;
        this.baseUrl = baseUrl;
    }

    @Override
    public String name() {
        return "Fireball";
    }

    @Override
    public List<DetectedObject> detect(LocalDate from, LocalDate to) {
        FireballResponse response;
        try {
            response = new ObjectMapper().readValue(client.get(URI.create(baseUrl + "?date-min=" + from + "&date-max=" + to)), FireballResponse.class);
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

    private DetectedObject toDetectedObject(List<String> fields, List<String> row) {
        String date = row.get(fields.indexOf("date"));
        String energy = row.get(fields.indexOf("impact-e"));
        String velocity = row.get(fields.indexOf("vel"));
        return new DetectedObject("FB-" + date.replaceAll("[^0-9]", ""), ObjectKind.FIREBALL, "Fireball " + date,
                LocalDateTime.parse(date, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")).toInstant(ZoneOffset.UTC), null, null,
                velocity == null ? null : Double.parseDouble(velocity), false, energy == null ? null : Double.parseDouble(energy));
    }
}
