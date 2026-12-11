package telescope.command;

import telescope.Telescope;

public interface TelescopeCommand {

    void execute(Telescope telescope);

    String describe();
}
