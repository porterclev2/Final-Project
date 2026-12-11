package telescope.command;

import telescope.Telescope;
import telescope.hardware.Target;

public class SlewCommand implements TelescopeCommand {

    private final Target target;

    public SlewCommand(Target target) {
        this.target = target;
    }

    @Override
    public void execute(Telescope telescope) {
        telescope.slew(target);
    }

    @Override
    public String describe() {
        return "Slew to " + target.name() + " at azimuth " + target.azimuth() + ", altitude " + target.altitude();
    }
}
