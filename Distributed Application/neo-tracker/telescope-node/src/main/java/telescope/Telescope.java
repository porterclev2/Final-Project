package telescope;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;

import common.events.TelescopeMode;
import common.events.TelescopeStatusChanged;
import common.messaging.EventPublisher;
import common.messaging.Routing;
import telescope.hardware.FaultInjector;
import telescope.hardware.Mount;
import telescope.hardware.Pacer;
import telescope.hardware.Target;
import telescope.hardware.TelescopeFaultException;

public class Telescope {

    private static final Logger log = LoggerFactory.getLogger(Telescope.class);

    private final String id;
    private final Mount mount;
    private final Pacer pacer;
    private final FaultInjector faults;
    private final EventPublisher publisher;
    private TelescopeMode mode = TelescopeMode.PARKED;
    private UUID taskId;

    public Telescope(String id, Mount mount, Pacer pacer, FaultInjector faults, EventPublisher publisher) {
        this.id = id;
        this.mount = mount;
        this.pacer = pacer;
        this.faults = faults;
        this.publisher = publisher;
    }

    public void slew(Target target) {
        if (mode == TelescopeMode.FAULT) {
            throw new TelescopeFaultException("Telescope " + id + " is in FAULT");
        }
        setMode(TelescopeMode.SLEWING);
        pacer.pause(mount.slewTo(target));
        setMode(TelescopeMode.TRACKING);
    }

    public void expose(double seconds) {
        if (mode == TelescopeMode.FAULT) {
            throw new TelescopeFaultException("Telescope " + id + " is in FAULT");
        }
        if (mode != TelescopeMode.TRACKING) {
            throw new IllegalStateException("Not tracking a target");
        }
        setMode(TelescopeMode.EXPOSING);
        try {
            faults.check("exposure");
        } catch (TelescopeFaultException e) {
            fail();
            throw e;
        }
        pacer.pause(seconds);
        setMode(TelescopeMode.TRACKING);
    }

    public void park() {
        if (mode == TelescopeMode.FAULT) {
            throw new TelescopeFaultException("Telescope " + id + " is in FAULT");
        }
        setMode(TelescopeMode.SLEWING);
        pacer.pause(mount.home());
        setMode(TelescopeMode.PARKED);
    }

    public void fail() {
        setMode(TelescopeMode.FAULT);
    }

    public void recover() {
        setMode(TelescopeMode.PARKED);
    }

    public void startTask(UUID taskId) {
        this.taskId = taskId;
    }

    public void finishTask() {
        taskId = null;
    }

    public String id() {
        return id;
    }

    public TelescopeMode mode() {
        return mode;
    }

    private void setMode(TelescopeMode mode) {
        this.mode = mode;
        try {
            publisher.publish(Routing.TELESCOPE_STATUS,
                    TelescopeStatusChanged.of(id, mode, mode == TelescopeMode.PARKED ? null : taskId));
        } catch (AmqpException e) {
            log.warn("Could not publish {} status: {}", mode, e.getMessage());
        }
    }
}
