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
import telescope.state.FaultState;
import telescope.state.ParkedState;
import telescope.state.TelescopeState;

public class Telescope {

    private static final Logger log = LoggerFactory.getLogger(Telescope.class);

    private final String id;
    private final Mount mount;
    private final Pacer pacer;
    private final FaultInjector faults;
    private final EventPublisher publisher;
    private TelescopeState state = new ParkedState();
    private UUID taskId;

    public Telescope(String id, Mount mount, Pacer pacer, FaultInjector faults, EventPublisher publisher) {
        this.id = id;
        this.mount = mount;
        this.pacer = pacer;
        this.faults = faults;
        this.publisher = publisher;
    }

    public void slew(Target target) {
        state.slew(this, target);
    }

    public void expose(double seconds) {
        state.expose(this, seconds);
    }

    public void park() {
        state.park(this);
    }

    public void fail() {
        changeState(new FaultState());
    }

    public void recover() {
        state.recover(this);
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
        return state.mode();
    }

    public Mount mount() {
        return mount;
    }

    public Pacer pacer() {
        return pacer;
    }

    public FaultInjector faults() {
        return faults;
    }

    public void changeState(TelescopeState state) {
        this.state = state;
        TelescopeMode mode = state.mode();
        try {
            publisher.publish(Routing.TELESCOPE_STATUS,
                    TelescopeStatusChanged.of(id, mode, mode == TelescopeMode.PARKED ? null : taskId));
        } catch (AmqpException e) {
            log.warn("Could not publish {} status: {}", mode, e.getMessage());
        }
    }
}
