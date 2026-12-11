package watch;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import common.events.TaskStatus;

public interface TaskViewRepository extends JpaRepository<TaskView, UUID> {

    List<TaskView> findByObjectId(String objectId);

    List<TaskView> findByStatus(TaskStatus status);
}
