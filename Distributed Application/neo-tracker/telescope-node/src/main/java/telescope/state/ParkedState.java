package telescope.state;

import common.events.TelescopeMode;
import telescope.Telescope;
import telescope.hardware.Target;

public class ParkedState implements TelescopeState {

    @Override
    public TelescopeMode mode() {
        return TelescopeMode.PARKED;
    }

    @Override
    public void slew(Telescope telescope, Target target) {
        telescope.changeState(new SlewingState());
        telescope.pacer().pause(telescope.mount().slewTo(target));
        telescope.changeState(new TrackingState());
    }

    @Override
    public void expose(Telescope telescope, double seconds) {
        throw new IllegalStateException("Not tracking a target");
    }

    @Override
    public void park(Telescope telescope) {
    }

    @Override
    public void recover(Telescope telescope) {
    }
}
