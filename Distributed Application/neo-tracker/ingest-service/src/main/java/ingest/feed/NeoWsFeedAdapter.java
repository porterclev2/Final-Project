package ingest.feed;

import java.net.URI;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import common.events.ObjectKind;
import ingest.client.FeedClient;

public class NeoWsFeedAdapter implements DetectionFeed {

    private final FeedClient client;
    private final String baseUrl;
    private final String apiKey;

    public NeoWsFeedAdapter(FeedClient client, String baseUrl, String apiKey) {
        this.client = client;
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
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
            URI uri = URI.create(baseUrl + "?start_date=" + start + "&end_date=" + end + "&api_key=" + apiKey);
            NeoWsFeedResponse response;
            try {
                response = json.readValue(client.get(uri), NeoWsFeedResponse.class);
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

    private DetectedObject toDetectedObject(NeoWsObject neo) {
        NeoWsApproach approach = neo.closeApproachData().get(0);
        NeoWsRange meters = neo.estimatedDiameter().meters();
        return new DetectedObject(neo.id(), ObjectKind.ASTEROID, neo.name(), Instant.ofEpochMilli(approach.epochDateCloseApproach()),
                (meters.estimatedDiameterMin() + meters.estimatedDiameterMax()) / 2,
                Double.parseDouble(approach.missDistance().kilometers()),
                Double.parseDouble(approach.relativeVelocity().kilometersPerSecond()), neo.isPotentiallyHazardousAsteroid(), null);
    }
}
