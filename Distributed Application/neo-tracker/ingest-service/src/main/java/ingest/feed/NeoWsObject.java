package ingest.feed;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record NeoWsObject(String id, String name, boolean isPotentiallyHazardousAsteroid, NeoWsDiameter estimatedDiameter,
        List<NeoWsApproach> closeApproachData) {
}
