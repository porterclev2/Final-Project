package assessment;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AssessmentController {

    private final AssessmentService service;

    public AssessmentController(AssessmentService service) {
        this.service = service;
    }

    @PostMapping("/assessments")
    public ResponseEntity<Void> assess(@RequestBody DetectedObjectDto dto) {
        service.assess(dto);
        return ResponseEntity.ok().build();
    }
}
