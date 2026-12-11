package ingest;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class IngestController {

    private final IngestService service;

    public IngestController(IngestService service) {
        this.service = service;
    }

    @PostMapping("/polls")
    public ResponseEntity<PollAccepted> poll(@RequestBody PollRequest request) {
        UUID pollId = UUID.randomUUID();
        CompletableFuture.runAsync(() -> service.poll(request.from(), request.to()));
        return ResponseEntity.accepted().body(new PollAccepted(pollId));
    }
}
