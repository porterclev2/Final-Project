package telescope.command;

import telescope.Telescope;

public class ExposeCommand implements TelescopeCommand {

    private final double seconds;
    private final int number;

    public ExposeCommand(double seconds, int number) {
        this.seconds = seconds;
        this.number = number;
    }

    @Override
    public void execute(Telescope telescope) {
        telescope.expose(seconds);
    }

    @Override
    public String describe() {
        return "Expose " + number + " for " + seconds + " s";
    }
}
