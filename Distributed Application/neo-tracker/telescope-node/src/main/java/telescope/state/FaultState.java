package telescope.state;

import common.events.TelescopeMode;
import telescope.Telescope;
import telescope.hardware.Target;
import telescope.hardware.TelescopeFaultException;

public class FaultState implements TelescopeState {

    @Override
    public TelescopeMode mode() {
        return TelescopeMode.FAULT;
    }

    @Override
    public void slew(Telescope telescope, Target target) {
        throw new TelescopeFaultException("Telescope " + telescope.id() + " is in FAULT");
    }

    @Override
    public void expose(Telescope telescope, double seconds) {
        throw new TelescopeFaultException("Telescope " + telescope.id() + " is in FAULT");
    }

    @Override
    public void park(Telescope telescope) {
        throw new TelescopeFaultException("Telescope " + telescope.id() + " is in FAULT");
    }

    @Override
    public void recover(Telescope telescope) {
        telescope.changeState(new ParkedState());
    }
}
