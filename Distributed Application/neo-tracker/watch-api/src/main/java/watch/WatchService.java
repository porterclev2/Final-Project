package watch;

import java.time.Instant;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WatchService {

    private final ObjectViewRepository objects;
    private final WatchRuleRepository rules;
    private final AlertRepository alerts;
    private final RestTemplate rest;
    private final String ingestUrl;
    private final String taskingUrl;

    public WatchService(ObjectViewRepository objects, WatchRuleRepository rules, AlertRepository alerts, RestTemplateBuilder builder,
            @Value("${watch.ingest-url}") String ingestUrl, @Value("${watch.tasking-url}") String taskingUrl) {
        this.objects = objects;
        this.rules = rules;
        this.alerts = alerts;
        this.rest = builder.build();
        this.ingestUrl = ingestUrl;
        this.taskingUrl = taskingUrl;
    }

    public UUID requestPoll(PollRequest request) {
        if (request == null || request.from() == null || request.to() == null) {
            throw new IllegalArgumentException("Both from and to dates are required");
        }
        if (request.to().isBefore(request.from())) {
            throw new IllegalArgumentException("The end date is before the start date");
        }
        return rest.postForObject(ingestUrl + "/polls", request, PollAccepted.class).pollId();
    }

    public List<ObjectView> objects(String level, String kind) {
        if (level != null && !List.of("NONE", "LOW", "ELEVATED", "HIGH").contains(level)) {
            throw new IllegalArgumentException("Unknown level: " + level);
        }
        if (kind != null && !List.of("ASTEROID", "FIREBALL").contains(kind)) {
            throw new IllegalArgumentException("Unknown kind: " + kind);
        }
        return objects.findAll().stream()
                .filter(o -> level == null || level.equals(o.getLevel()))
                .filter(o -> kind == null || kind.equals(o.getKind()))
                .sorted(Comparator.comparing(ObjectView::getApproachTime, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    public ObjectDetail object(String id) {
        ObjectView object = objects.findById(id).orElseThrow(() -> new NotFoundException("No object with id " + id));
        TaskDto[] tasks = rest.getForObject(taskingUrl + "/tasks?objectId={id}", TaskDto[].class, id);
        return new ObjectDetail(object, tasks == null ? List.of() : Arrays.asList(tasks));
    }

    public void requestObservation(String objectId) {
        ObjectView object = objects.findById(objectId).orElseThrow(() -> new NotFoundException("No object with id " + objectId));
        rest.postForEntity(taskingUrl + "/observations", Map.of("objectId", objectId, "targetName", object.getName()), Void.class);
    }

    public List<WatchRule> rules() {
        return rules.findAll();
    }

    public WatchRule addRule(WatchRuleRequest request) {
        if (request.owner() == null || request.owner().isBlank()) {
            throw new IllegalArgumentException("The owner is required");
        }
        if (request.minLevel() == null || !List.of("NONE", "LOW", "ELEVATED", "HIGH").contains(request.minLevel())) {
            throw new IllegalArgumentException("Unknown level: " + request.minLevel());
        }
        if (request.kind() != null && !List.of("ASTEROID", "FIREBALL").contains(request.kind())) {
            throw new IllegalArgumentException("Unknown kind: " + request.kind());
        }
        WatchRule rule = new WatchRule();
        rule.setOwner(request.owner());
        rule.setMinLevel(request.minLevel());
        rule.setKind(request.kind());
        rule.setMaxMissDistanceKm(request.maxMissDistanceKm());
        return rules.save(rule);
    }

    public void deleteRule(long id) {
        if (!rules.existsById(id)) {
            throw new NotFoundException("No watch rule with id " + id);
        }
        rules.deleteById(id);
    }

    public List<Alert> alerts() {
        return alerts.findAll().stream().sorted(Comparator.comparing(Alert::getCreatedAt).reversed()).toList();
    }

    public List<TaskDto> tasks(String status) {
        if (status == null) {
            return Arrays.asList(rest.getForObject(taskingUrl + "/tasks", TaskDto[].class));
        }
        if (!List.of("QUEUED", "IN_PROGRESS", "COMPLETED", "FAILED").contains(status)) {
            throw new IllegalArgumentException("Unknown status: " + status);
        }
        return Arrays.asList(rest.getForObject(taskingUrl + "/tasks?status={status}", TaskDto[].class, status));
    }

    public List<TelescopeDto> telescopes() {
        return Arrays.asList(rest.getForObject(taskingUrl + "/telescopes", TelescopeDto[].class));
    }

    public void recordAssessment(AssessmentDto dto) {
        ObjectView object = objects.findById(dto.objectId()).orElseGet(ObjectView::new);
        object.setObjectId(dto.objectId());
        object.setKind(dto.kind());
        object.setName(dto.name());
        object.setApproachTime(dto.approachTime());
        object.setDiameterMeters(dto.diameterMeters());
        object.setMissDistanceKm(dto.missDistanceKm());
        object.setLevel(dto.level());
        object.setRule(dto.rule());
        object.setReason(dto.reason());
        object.setUpdatedAt(Instant.now());
        objects.save(object);
        for (WatchRule rule : rules.findAll()) {
            if (matches(rule, object) && !alerts.existsByRuleIdAndObjectId(rule.getId(), object.getObjectId())) {
                Alert alert = new Alert();
                alert.setRuleId(rule.getId());
                alert.setOwner(rule.getOwner());
                alert.setObjectId(object.getObjectId());
                alert.setObjectName(object.getName());
                alert.setLevel(object.getLevel());
                alert.setCreatedAt(Instant.now());
                alerts.save(alert);
            }
        }
    }

    private boolean matches(WatchRule rule, ObjectView object) {
        List<String> levels = List.of("NONE", "LOW", "ELEVATED", "HIGH");
        if (levels.indexOf(object.getLevel()) < levels.indexOf(rule.getMinLevel())) {
            return false;
        }
        if (rule.getKind() != null && !rule.getKind().equals(object.getKind())) {
            return false;
        }
        return rule.getMaxMissDistanceKm() == null
                || (object.getMissDistanceKm() != null && object.getMissDistanceKm() <= rule.getMaxMissDistanceKm());
    }
}
