package telescope.command;

import telescope.Telescope;

public class ParkCommand implements TelescopeCommand {

    @Override
    public void execute(Telescope telescope) {
        telescope.park();
    }

    @Override
    public String describe() {
        return "Park";
    }
}
