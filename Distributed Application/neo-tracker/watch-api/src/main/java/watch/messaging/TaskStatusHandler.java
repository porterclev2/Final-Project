package watch.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import common.events.TaskStatusChanged;
import common.messaging.EventHandler;
import watch.WatchService;

@Component
public class TaskStatusHandler extends EventHandler<TaskStatusChanged> {

    private final WatchService service;

    public TaskStatusHandler(WatchService service) {
        this.service = service;
    }

    @RabbitListener(queues = "watch.task-status")
    public void receive(TaskStatusChanged event) {
        onEvent(event);
    }

    @Override
    protected void handle(TaskStatusChanged event) {
        service.recordTask(event);
    }
}
