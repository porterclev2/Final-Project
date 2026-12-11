package watch;

import java.util.List;

public record ObjectDetail(ObjectView object, List<TaskView> tasks) {
}
