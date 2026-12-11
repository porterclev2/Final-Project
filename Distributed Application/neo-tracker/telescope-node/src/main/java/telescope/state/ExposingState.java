package telescope.state;

import common.events.TelescopeMode;
import telescope.Telescope;
import telescope.hardware.Target;

public class ExposingState implements TelescopeState {

    @Override
    public TelescopeMode mode() {
        return TelescopeMode.EXPOSING;
    }

    @Override
    public void slew(Telescope telescope, Target target) {
        throw new IllegalStateException("Telescope is exposing");
    }

    @Override
    public void expose(Telescope telescope, double seconds) {
        throw new IllegalStateException("Telescope is exposing");
    }

    @Override
    public void park(Telescope telescope) {
        throw new IllegalStateException("Telescope is exposing");
    }

    @Override
    public void recover(Telescope telescope) {
        throw new IllegalStateException("Telescope is exposing");
    }
}
