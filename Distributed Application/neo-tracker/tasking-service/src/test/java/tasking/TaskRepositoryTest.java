package tasking;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import common.events.TaskStatus;

@DataJpaTest
public class TaskRepositoryTest {

    @Autowired
    TaskRepository repository;

    @Test
    public void testExistsByObjectId() {
        TaskRecord task = new TaskRecord();
        task.setTaskId(UUID.randomUUID());
        task.setObjectId("3901001");
        task.setStatus(TaskStatus.QUEUED);
        task.setCreatedAt(Instant.now());
        repository.save(task);
        assertTrue(repository.existsByObjectId("3901001"));
        assertFalse(repository.existsByObjectId("3901002"));
    }
}
