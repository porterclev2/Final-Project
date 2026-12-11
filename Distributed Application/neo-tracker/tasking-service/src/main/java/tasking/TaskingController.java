package tasking;

import java.util.Collection;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TaskingController {

    private final TaskingService service;

    public TaskingController(TaskingService service) {
        this.service = service;
    }

    @PostMapping("/assessments")
    public ResponseEntity<Void> onAssessment(@RequestBody AssessmentDto dto) {
        service.planFor(dto);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/observations")
    public ResponseEntity<Void> requestObservation(@RequestBody ObservationRequestDto dto) {
        service.requestObservation(dto.objectId(), dto.targetName());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/telescopes/{id}/status")
    public ResponseEntity<Void> updateTelescope(@PathVariable String id, @RequestBody TelescopeStatusDto dto) {
        service.updateTelescope(new TelescopeStatusDto(id, dto.status(), dto.taskId(), dto.updatedAt()));
        return ResponseEntity.ok().build();
    }

    @GetMapping("/tasks")
    public List<TaskRecord> tasks(@RequestParam(required = false) String status, @RequestParam(required = false) String objectId) {
        return service.tasks(status, objectId);
    }

    @GetMapping("/telescopes")
    public Collection<TelescopeStatusDto> telescopes() {
        return service.telescopes();
    }
}
