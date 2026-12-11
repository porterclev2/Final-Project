package ingest.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import common.events.PollRequested;
import common.messaging.EventHandler;
import ingest.IngestService;

@Component
public class PollRequestedHandler extends EventHandler<PollRequested> {

    private final IngestService service;

    public PollRequestedHandler(IngestService service) {
        this.service = service;
    }

    @RabbitListener(queues = "ingest.poll-requested")
    public void receive(PollRequested event) {
        onEvent(event);
    }

    @Override
    protected void handle(PollRequested event) {
        service.poll(event.pollId(), event.from(), event.to());
    }
}
