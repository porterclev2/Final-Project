package watch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import common.events.TaskStatus;

@DataJpaTest
public class TaskViewRepositoryTest {

    @Autowired
    TaskViewRepository repository;

    TaskView task(String objectId, TaskStatus status) {
        TaskView task = new TaskView();
        task.setTaskId(UUID.randomUUID());
        task.setObjectId(objectId);
        task.setStatus(status);
        return repository.save(task);
    }

    @Test
    public void testFindByObjectId() {
        TaskView first = task("3901001", TaskStatus.QUEUED);
        task("3901002", TaskStatus.QUEUED);
        assertEquals(List.of(first.getTaskId()), repository.findByObjectId("3901001").stream().map(TaskView::getTaskId).toList());
        assertTrue(repository.findByObjectId("missing").isEmpty());
    }

    @Test
    public void testFindByStatus() {
        task("3901001", TaskStatus.QUEUED);
        TaskView done = task("3901001", TaskStatus.COMPLETED);
        assertEquals(List.of(done.getTaskId()), repository.findByStatus(TaskStatus.COMPLETED).stream().map(TaskView::getTaskId).toList());
        assertTrue(repository.findByStatus(TaskStatus.FAILED).isEmpty());
    }
}
