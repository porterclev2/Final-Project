package ingest.feed;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import common.events.ObjectKind;

public class NeoWsFeedAdapter implements DetectionFeed {

    private final RestTemplate rest;
    private final String baseUrl;
    private final String apiKey;
    private final boolean offline;

    public NeoWsFeedAdapter(RestTemplate rest, String baseUrl, String apiKey, boolean offline) {
        this.rest = rest;
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.offline = offline;
    }

    @Override
    public String name() {
        return "NeoWs";
    }

    @Override
    public List<DetectedObject> detect(LocalDate from, LocalDate to) {
        ObjectMapper json = new ObjectMapper();
        List<DetectedObject> objects = new ArrayList<>();
        LocalDate start = from;
        while (!start.isAfter(to)) {
            LocalDate end = start.plusDays(7).isAfter(to) ? to : start.plusDays(7);
            String url = baseUrl + "?start_date=" + start + "&end_date=" + end + "&api_key=" + apiKey;
            NeoWsFeedResponse response;
            try {
                response = json.readValue(fetch(url), NeoWsFeedResponse.class);
            } catch (JsonProcessingException e) {
                throw new IllegalStateException("NeoWs returned invalid JSON", e);
            }
            if (response.nearEarthObjects() != null) {
                for (List<NeoWsObject> day : response.nearEarthObjects().values()) {
                    for (NeoWsObject neo : day) {
                        if (neo.closeApproachData() != null && !neo.closeApproachData().isEmpty()) {
                            objects.add(toDetectedObject(neo));
                        }
                    }
                }
            }
            start = end.plusDays(1);
        }
        return objects;
    }

    private String fetch(String url) {
        if (offline) {
            try (InputStream in = getClass().getClassLoader().getResourceAsStream("offline/neows-feed.json")) {
                if (in == null) {
                    throw new IllegalStateException("Missing offline resource offline/neows-feed.json");
                }
                return new String(in.readAllBytes(), StandardCharsets.UTF_8);
            } catch (IOException e) {
                throw new IllegalStateException("Could not read offline resource offline/neows-feed.json", e);
            }
        }
        return rest.getForObject(url, String.class);
    }

    private DetectedObject toDetectedObject(NeoWsObject neo) {
        NeoWsApproach approach = neo.closeApproachData().get(0);
        NeoWsRange meters = neo.estimatedDiameter().meters();
        return new DetectedObject(neo.id(), ObjectKind.ASTEROID, neo.name(), Instant.ofEpochMilli(approach.epochDateCloseApproach()),
                (meters.estimatedDiameterMin() + meters.estimatedDiameterMax()) / 2,
                Double.parseDouble(approach.missDistance().kilometers()),
                Double.parseDouble(approach.relativeVelocity().kilometersPerSecond()), neo.isPotentiallyHazardousAsteroid(), null);
    }
}
