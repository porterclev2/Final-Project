package telescope.command;

import java.util.ArrayList;
import java.util.List;

import common.events.ObservationTask;
import telescope.Telescope;
import telescope.hardware.Target;

public class ObservationSequencer {

    private final Telescope telescope;
    private final List<String> log = new ArrayList<>();

    public ObservationSequencer(Telescope telescope) {
        this.telescope = telescope;
    }

    public static List<TelescopeCommand> commandsFor(ObservationTask task) {
        List<TelescopeCommand> commands = new ArrayList<>();
        commands.add(new SlewCommand(Target.forName(task.targetName())));
        for (int i = 1; i <= task.exposures(); i++) {
            commands.add(new ExposeCommand(task.exposureSeconds(), i));
        }
        commands.add(new ParkCommand());
        return commands;
    }

    public int run(List<TelescopeCommand> commands) {
        log.clear();
        int exposures = 0;
        for (TelescopeCommand command : commands) {
            command.execute(telescope);
            log.add(command.describe());
            if (command instanceof ExposeCommand) {
                exposures++;
            }
        }
        return exposures;
    }

    public List<String> log() {
        return List.copyOf(log);
    }
}
