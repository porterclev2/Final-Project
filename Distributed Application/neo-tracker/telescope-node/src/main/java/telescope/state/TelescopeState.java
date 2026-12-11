package telescope.state;

import common.events.TelescopeMode;
import telescope.Telescope;
import telescope.hardware.Target;

public interface TelescopeState {

    TelescopeMode mode();

    void slew(Telescope telescope, Target target);

    void expose(Telescope telescope, double seconds);

    void park(Telescope telescope);

    void recover(Telescope telescope);
}
