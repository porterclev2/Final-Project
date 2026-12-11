package ui;

import service.ObdAnalyticsFacade;

public class StartRecordingCommand implements MenuCommand {
    private final ObdAnalyticsFacade facade;

    public StartRecordingCommand(ObdAnalyticsFacade facade) {
        this.facade = facade;
    }

    @Override
    public String label() {
        return "Start Recording";
    }

    @Override
    public void execute() {
        try {
            System.out.println("Recording session " + facade.startRecording());
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }
}
