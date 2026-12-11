package telescope.state;

import common.events.TelescopeMode;
import telescope.Telescope;
import telescope.hardware.Target;
import telescope.hardware.TelescopeFaultException;

public class TrackingState implements TelescopeState {

    @Override
    public TelescopeMode mode() {
        return TelescopeMode.TRACKING;
    }

    @Override
    public void slew(Telescope telescope, Target target) {
        telescope.changeState(new SlewingState());
        telescope.pacer().pause(telescope.mount().slewTo(target));
        telescope.changeState(new TrackingState());
    }

    @Override
    public void expose(Telescope telescope, double seconds) {
        telescope.changeState(new ExposingState());
        try {
            telescope.faults().check("exposure");
        } catch (TelescopeFaultException e) {
            telescope.changeState(new FaultState());
            throw e;
        }
        telescope.pacer().pause(seconds);
        telescope.changeState(new TrackingState());
    }

    @Override
    public void park(Telescope telescope) {
        telescope.changeState(new SlewingState());
        telescope.pacer().pause(telescope.mount().home());
        telescope.changeState(new ParkedState());
    }

    @Override
    public void recover(Telescope telescope) {
        telescope.changeState(new ParkedState());
    }
}
