package ui;

import service.ObdAnalyticsFacade;

public class StopRecordingCommand implements MenuCommand {
    private final ObdAnalyticsFacade facade;

    public StopRecordingCommand(ObdAnalyticsFacade facade) {
        this.facade = facade;
    }

    @Override
    public String label() {
        return "Stop Recording";
    }

    @Override
    public void execute() {
        try {
            System.out.println("Saved " + facade.stopRecording() + " readings");
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }
}
