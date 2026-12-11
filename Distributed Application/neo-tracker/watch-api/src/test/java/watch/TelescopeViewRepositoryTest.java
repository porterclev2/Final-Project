package watch;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import common.events.TelescopeMode;

@DataJpaTest
public class TelescopeViewRepositoryTest {

    @Autowired
    TelescopeViewRepository repository;

    @Test
    public void testSaveReplacesSameTelescope() {
        TelescopeView parked = new TelescopeView();
        parked.setTelescopeId("scope-1");
        parked.setMode(TelescopeMode.PARKED);
        repository.save(parked);
        TelescopeView slewing = new TelescopeView();
        slewing.setTelescopeId("scope-1");
        slewing.setMode(TelescopeMode.SLEWING);
        repository.save(slewing);
        assertEquals(1, repository.count());
        assertEquals(TelescopeMode.SLEWING, repository.findById("scope-1").get().getMode());
    }
}
