package assessment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import common.events.ThreatLevel;

@DataJpaTest
public class AssessmentRepositoryTest {

    @Autowired
    AssessmentRepository repository;

    @Test
    public void testSaveAndFindById() {
        Assessment assessment = new Assessment();
        assessment.setObjectId("3901001");
        assessment.setLevel(ThreatLevel.HIGH);
        repository.save(assessment);
        assertEquals(ThreatLevel.HIGH, repository.findById("3901001").get().getLevel());
    }

    @Test
    public void testSaveReplacesSameObjectId() {
        Assessment first = new Assessment();
        first.setObjectId("3901001");
        first.setLevel(ThreatLevel.LOW);
        repository.save(first);
        Assessment second = new Assessment();
        second.setObjectId("3901001");
        second.setLevel(ThreatLevel.HIGH);
        repository.save(second);
        assertEquals(1, repository.count());
        assertEquals(ThreatLevel.HIGH, repository.findById("3901001").get().getLevel());
        assertTrue(repository.findById("missing").isEmpty());
    }
}
