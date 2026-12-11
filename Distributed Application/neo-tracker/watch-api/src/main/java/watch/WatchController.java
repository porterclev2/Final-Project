package watch;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WatchController {

    private final WatchService service;

    public WatchController(WatchService service) {
        this.service = service;
    }

    @PostMapping("/api/polls")
    public ResponseEntity<PollAccepted> poll(@RequestBody PollRequest request) {
        return ResponseEntity.accepted().body(new PollAccepted(service.requestPoll(request)));
    }

    @GetMapping("/api/objects")
    public List<ObjectView> objects(@RequestParam(required = false) String level, @RequestParam(required = false) String kind) {
        return service.objects(level, kind);
    }

    @GetMapping("/api/objects/{id}")
    public ObjectDetail object(@PathVariable String id) {
        return service.object(id);
    }

    @PostMapping("/api/objects/{id}/observations")
    public ResponseEntity<ObservationAccepted> requestObservation(@PathVariable String id) {
        service.requestObservation(id);
        return ResponseEntity.accepted().body(new ObservationAccepted(id, "REQUESTED"));
    }

    @GetMapping("/api/watchlist")
    public List<WatchRule> rules() {
        return service.rules();
    }

    @PostMapping("/api/watchlist")
    public ResponseEntity<WatchRule> addRule(@RequestBody WatchRuleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addRule(request));
    }

    @DeleteMapping("/api/watchlist/{id}")
    public ResponseEntity<Void> deleteRule(@PathVariable long id) {
        service.deleteRule(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/alerts")
    public List<Alert> alerts() {
        return service.alerts();
    }

    @GetMapping("/api/tasks")
    public List<TaskDto> tasks(@RequestParam(required = false) String status) {
        return service.tasks(status);
    }

    @GetMapping("/api/telescopes")
    public List<TelescopeDto> telescopes() {
        return service.telescopes();
    }

    @PostMapping("/internal/assessments")
    public ResponseEntity<Void> recordAssessment(@RequestBody AssessmentDto dto) {
        service.recordAssessment(dto);
        return ResponseEntity.ok().build();
    }
}
