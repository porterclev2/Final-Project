package acceptance;

import static io.restassured.RestAssured.get;
import static io.restassured.RestAssured.given;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;

public class UseCaseAcceptanceTest {

    static final Duration TIMEOUT = Duration.ofSeconds(180);
    static final Set<String> ALL_OBJECTS = Set.of("3901001", "3901002", "3901003", "3901004", "3901005",
            "FB-20261208031427", "FB-20261205210755");

    @BeforeAll
    static void startScenario() {
        RestAssured.baseURI = System.getProperty("api.url", "http://localhost:8080");
        await().atMost(TIMEOUT).pollInterval(Duration.ofSeconds(2)).ignoreExceptions()
                .until(() -> get("/api/watchlist").statusCode() == 200);
        given().contentType(ContentType.JSON).body("{\"owner\":\"Jade\",\"minLevel\":\"ELEVATED\",\"kind\":\"ASTEROID\"}")
                .post("/api/watchlist").then().statusCode(201);
        given().contentType(ContentType.JSON).body("{\"from\":\"2026-12-05\",\"to\":\"2026-12-12\"}")
                .post("/api/polls").then().statusCode(202);
        await().atMost(TIMEOUT).pollInterval(Duration.ofSeconds(1))
                .until(() -> objectIds(get("/api/objects").jsonPath()).containsAll(ALL_OBJECTS));
    }

    static Set<String> objectIds(JsonPath json) {
        return Set.copyOf(json.getList("objectId", String.class));
    }

    static Map<String, Object> object(String id) {
        return get("/api/objects/" + id).then().statusCode(200).extract().jsonPath().getMap("object");
    }

    static List<String> taskStatuses(String id) {
        return get("/api/objects/" + id).then().statusCode(200).extract().jsonPath().getList("tasks.status", String.class);
    }

    static void assertAssessed(String id, String kind, String level, String rule) {
        Map<String, Object> object = object(id);
        assertEquals(kind, object.get("kind"));
        assertEquals(level, object.get("level"));
        assertEquals(rule, object.get("rule"));
        assertTrue(object.get("reason") instanceof String reason && !reason.isBlank());
    }

    @Test
    public void uc001DetectAsteroidCloseApproaches() {
        assertAssessed("3901001", "ASTEROID", "HIGH", "ImpactCorridorRule");
        assertAssessed("3901002", "ASTEROID", "ELEVATED", "HazardousAsteroidRule");
        assertAssessed("3901003", "ASTEROID", "ELEVATED", "CloseApproachRule");
        assertAssessed("3901004", "ASTEROID", "NONE", "DistantObjectRule");
        assertAssessed("3901005", "ASTEROID", "LOW", "DefaultRule");
    }

    @Test
    public void uc001RejectsEndBeforeStart() {
        given().contentType(ContentType.JSON).body("{\"from\":\"2026-12-12\",\"to\":\"2026-12-05\"}")
                .post("/api/polls").then().statusCode(400);
    }

    @Test
    public void uc002DetectFireballs() {
        assertAssessed("FB-20261208031427", "FIREBALL", "ELEVATED", "FireballEnergyRule");
        assertAssessed("FB-20261205210755", "FIREBALL", "LOW", "FireballEnergyRule");
    }

    @Test
    public void uc003BrowseByLevelAndKind() {
        JsonPath high = get("/api/objects?level=HIGH").then().statusCode(200).extract().jsonPath();
        assertEquals(Set.of("HIGH"), Set.copyOf(high.getList("level", String.class)));
        assertTrue(objectIds(high).contains("3901001"));
        JsonPath fireballs = get("/api/objects?kind=FIREBALL").then().statusCode(200).extract().jsonPath();
        assertEquals(Set.of("FB-20261208031427", "FB-20261205210755"), objectIds(fireballs));
        JsonPath elevatedAsteroids = get("/api/objects?level=ELEVATED&kind=ASTEROID").then().statusCode(200).extract().jsonPath();
        assertEquals(Set.of("3901002", "3901003"), objectIds(elevatedAsteroids));
    }

    @Test
    public void uc003RejectsUnknownValuesAndIds() {
        get("/api/objects?level=BOGUS").then().statusCode(400);
        get("/api/objects?kind=COMET").then().statusCode(400);
        get("/api/objects/0000000").then().statusCode(404);
    }

    @Test
    public void uc004ManageWatchlist() {
        int id = given().contentType(ContentType.JSON).body("{\"owner\":\"Kyle\",\"minLevel\":\"HIGH\",\"maxMissDistanceKm\":384400}")
                .post("/api/watchlist").then().statusCode(201).extract().path("id");
        List<Integer> ids = get("/api/watchlist").then().statusCode(200).extract().jsonPath().getList("id", Integer.class);
        assertTrue(ids.contains(id));
        given().delete("/api/watchlist/" + id).then().statusCode(204);
        given().delete("/api/watchlist/" + id).then().statusCode(404);
    }

    @Test
    public void uc004RejectsInvalidRules() {
        given().contentType(ContentType.JSON).body("{\"owner\":\" \",\"minLevel\":\"HIGH\"}").post("/api/watchlist").then().statusCode(400);
        given().contentType(ContentType.JSON).body("{\"owner\":\"Kyle\",\"minLevel\":\"SEVERE\"}").post("/api/watchlist").then().statusCode(400);
        given().contentType(ContentType.JSON).body("{\"owner\":\"Kyle\",\"minLevel\":\"HIGH\",\"kind\":\"COMET\"}")
                .post("/api/watchlist").then().statusCode(400);
    }

    @Test
    public void uc005ReviewWatchlistAlerts() {
        JsonPath alerts = get("/api/alerts").then().statusCode(200).extract().jsonPath();
        Set<String> jadeObjects = alerts.getList("findAll { it.owner == 'Jade' }.objectId", String.class).stream()
                .collect(Collectors.toSet());
        assertEquals(Set.of("3901001", "3901002", "3901003"), jadeObjects);
    }

    @Test
    public void uc006AutomaticFollowUp() {
        await().atMost(TIMEOUT).pollInterval(Duration.ofSeconds(2))
                .until(() -> taskStatuses("3901001").equals(List.of("COMPLETED", "COMPLETED", "COMPLETED")));
        await().atMost(TIMEOUT).pollInterval(Duration.ofSeconds(2))
                .until(() -> taskStatuses("3901002").equals(List.of("COMPLETED")));
        await().atMost(TIMEOUT).pollInterval(Duration.ofSeconds(2))
                .until(() -> taskStatuses("3901003").equals(List.of("COMPLETED")));
        assertTrue(taskStatuses("3901004").isEmpty());
        assertTrue(taskStatuses("FB-20261208031427").isEmpty());
    }

    @Test
    public void uc006ManualFollowUp() {
        int before = taskStatuses("3901005").size();
        Map<String, Object> accepted = given().post("/api/objects/3901005/observations").then().statusCode(202)
                .extract().jsonPath().getMap("");
        assertEquals(Map.of("objectId", "3901005", "status", "REQUESTED"), accepted);
        await().atMost(TIMEOUT).pollInterval(Duration.ofSeconds(2)).until(() -> {
            List<String> statuses = taskStatuses("3901005");
            return statuses.size() == before + 1 && statuses.stream().allMatch("COMPLETED"::equals);
        });
        given().post("/api/objects/0000000/observations").then().statusCode(404);
    }

    @Test
    public void uc007MonitorTelescopeFleet() {
        await().atMost(TIMEOUT).pollInterval(Duration.ofSeconds(2)).until(() -> Set.copyOf(
                get("/api/telescopes").jsonPath().getList("telescopeId", String.class)).containsAll(Set.of("scope-1", "scope-2")));
        List<String> modes = get("/api/telescopes").jsonPath().getList("status", String.class);
        assertTrue(List.of("PARKED", "SLEWING", "TRACKING", "EXPOSING", "FAULT").containsAll(modes));
        List<String> completed = get("/api/tasks?status=COMPLETED").then().statusCode(200).extract().jsonPath()
                .getList("status", String.class);
        assertTrue(completed.stream().allMatch("COMPLETED"::equals));
        get("/api/tasks?status=BOGUS").then().statusCode(400);
    }
}
