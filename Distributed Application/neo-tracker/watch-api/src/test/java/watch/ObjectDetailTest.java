package watch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.List;

import org.junit.jupiter.api.Test;

public class ObjectDetailTest {

    ObjectView object = new ObjectView();
    List<TaskView> tasks = List.of();
    ObjectDetail dto = new ObjectDetail(object, tasks);

    @Test
    public void testAccessors() {
        assertSame(object, dto.object());
        assertSame(tasks, dto.tasks());
    }

    @Test
    public void testEquals() {
        assertEquals(new ObjectDetail(object, List.of()), dto);
        assertNotEquals(new ObjectDetail(new ObjectView(), tasks), dto);
    }

    @Test
    public void testToString() {
        assertEquals("ObjectDetail[object=" + object + ", tasks=[]]", dto.toString());
    }
}
