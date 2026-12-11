package watch;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import common.events.ObjectAssessed;
import common.events.ObjectKind;
import common.events.ObservationRequested;
import common.events.PollRequested;
import common.events.TaskStatus;
import common.events.TaskStatusChanged;
import common.events.TelescopeStatusChanged;
import common.events.ThreatLevel;
import common.messaging.EventPublisher;
import common.messaging.Routing;

@Service
public class WatchService {

    private final ObjectViewRepository objects;
    private final TaskViewRepository tasks;
    private final TelescopeViewRepository telescopes;
    private final WatchRuleRepository rules;
    private final AlertRepository alerts;
    private final EventPublisher publisher;

    public WatchService(ObjectViewRepository objects, TaskViewRepository tasks, TelescopeViewRepository telescopes,
            WatchRuleRepository rules, AlertRepository alerts, EventPublisher publisher) {
        this.objects = objects;
        this.tasks = tasks;
        this.telescopes = telescopes;
        this.rules = rules;
        this.alerts = alerts;
        this.publisher = publisher;
    }

    public UUID requestPoll(PollRequest request) {
        if (request == null || request.from() == null || request.to() == null) {
            throw new IllegalArgumentException("Both from and to dates are required");
        }
        if (request.to().isBefore(request.from())) {
            throw new IllegalArgumentException("The end date is before the start date");
        }
        UUID pollId = UUID.randomUUID();
        publisher.publish(Routing.POLL_REQUESTED, PollRequested.of(pollId, request.from(), request.to()));
        return pollId;
    }

    public List<ObjectView> objects(ThreatLevel level, ObjectKind kind) {
        return objects.findAll().stream()
                .filter(o -> level == null || level == o.getLevel())
                .filter(o -> kind == null || kind == o.getKind())
                .sorted(Comparator.comparing(ObjectView::getApproachTime, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    public ObjectDetail object(String id) {
        ObjectView object = objects.findById(id).orElseThrow(() -> new NotFoundException("No object with id " + id));
        return new ObjectDetail(object, tasks.findByObjectId(id));
    }

    public void requestObservation(String objectId) {
        ObjectView object = objects.findById(objectId).orElseThrow(() -> new NotFoundException("No object with id " + objectId));
        publisher.publish(Routing.OBSERVATION_REQUESTED, ObservationRequested.of(objectId, object.getName(), "analyst"));
    }

    public List<WatchRule> rules() {
        return rules.findAll();
    }

    public WatchRule addRule(WatchRuleRequest request) {
        if (request.owner() == null || request.owner().isBlank()) {
            throw new IllegalArgumentException("The owner is required");
        }
        if (request.minLevel() == null) {
            throw new IllegalArgumentException("The minimum level is required");
        }
        WatchRule rule = new WatchRule();
        rule.setOwner(request.owner());
        rule.setMinLevel(ThreatLevel.valueOf(request.minLevel()));
        rule.setKind(request.kind() == null ? null : ObjectKind.valueOf(request.kind()));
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

    public List<TaskView> tasks(TaskStatus status) {
        return status == null ? tasks.findAll() : tasks.findByStatus(status);
    }

    public List<TelescopeView> telescopes() {
        return telescopes.findAll().stream().sorted(Comparator.comparing(TelescopeView::getTelescopeId)).toList();
    }

    public void recordAssessment(ObjectAssessed event) {
        ObjectView object = objects.findById(event.objectId()).orElseGet(ObjectView::new);
        object.setObjectId(event.objectId());
        object.setKind(event.kind());
        object.setName(event.name());
        object.setApproachTime(event.approachTime());
        object.setDiameterMeters(event.diameterMeters());
        object.setMissDistanceKm(event.missDistanceKm());
        object.setLevel(event.level());
        object.setRule(event.rule());
        object.setReason(event.reason());
        object.setUpdatedAt(event.occurredAt());
        objects.save(object);
        for (WatchRule rule : rules.findAll()) {
            if (rule.matches(object) && !alerts.existsByRuleIdAndObjectId(rule.getId(), object.getObjectId())) {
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

    public void recordTask(TaskStatusChanged event) {
        TaskView task = tasks.findById(event.taskId()).orElseGet(TaskView::new);
        task.setTaskId(event.taskId());
        task.setObjectId(event.objectId());
        task.setTargetName(event.targetName());
        task.setStatus(event.status());
        task.setTelescopeId(event.telescopeId());
        task.setUpdatedAt(event.occurredAt());
        tasks.save(task);
    }

    public void recordTelescope(TelescopeStatusChanged event) {
        TelescopeView telescope = telescopes.findById(event.telescopeId()).orElseGet(TelescopeView::new);
        telescope.setTelescopeId(event.telescopeId());
        telescope.setMode(event.mode());
        telescope.setTaskId(event.taskId());
        telescope.setUpdatedAt(event.occurredAt());
        telescopes.save(telescope);
    }
}
