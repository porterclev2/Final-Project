package watch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import common.events.ThreatLevel;

@DataJpaTest
public class ObjectViewRepositoryTest {

    @Autowired
    ObjectViewRepository repository;

    @Test
    public void testSaveAndFindById() {
        ObjectView object = new ObjectView();
        object.setObjectId("3901001");
        object.setLevel(ThreatLevel.HIGH);
        repository.save(object);
        assertEquals(ThreatLevel.HIGH, repository.findById("3901001").get().getLevel());
        assertTrue(repository.findById("missing").isEmpty());
    }
}
