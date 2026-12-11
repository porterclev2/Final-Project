package watch;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
public class AlertRepositoryTest {

    @Autowired
    AlertRepository repository;

    @Test
    public void testExistsByRuleIdAndObjectId() {
        Alert alert = new Alert();
        alert.setRuleId(1L);
        alert.setObjectId("3901001");
        assertNotNull(repository.save(alert).getId());
        assertTrue(repository.existsByRuleIdAndObjectId(1L, "3901001"));
        assertFalse(repository.existsByRuleIdAndObjectId(2L, "3901001"));
        assertFalse(repository.existsByRuleIdAndObjectId(1L, "3901002"));
    }
}
