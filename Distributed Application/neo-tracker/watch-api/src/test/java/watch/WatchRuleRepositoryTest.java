package watch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import common.events.ThreatLevel;

@DataJpaTest
public class WatchRuleRepositoryTest {

    @Autowired
    WatchRuleRepository repository;

    @Test
    public void testSaveGeneratesId() {
        WatchRule rule = new WatchRule();
        rule.setOwner("Jade");
        rule.setMinLevel(ThreatLevel.ELEVATED);
        WatchRule saved = repository.save(rule);
        assertNotNull(saved.getId());
        assertEquals("Jade", repository.findById(saved.getId()).get().getOwner());
        repository.deleteById(saved.getId());
        assertFalse(repository.existsById(saved.getId()));
    }
}
