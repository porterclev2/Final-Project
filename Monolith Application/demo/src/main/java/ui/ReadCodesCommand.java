package ui;

import java.util.List;

import model.TroubleCode;
import service.ObdAnalyticsFacade;

public class ReadCodesCommand implements MenuCommand {
    private final ObdAnalyticsFacade facade;

    public ReadCodesCommand(ObdAnalyticsFacade facade) {
        this.facade = facade;
    }

    @Override
    public String label() {
        return "Read Codes";
    }

    @Override
    public void execute() {
        if (!facade.isConnected()) {
            System.out.println("Not connected. Choose Connect first");
            return;
        }
        List<TroubleCode> codes;
        try {
            codes = facade.readTroubleCodes();
        } catch (RuntimeException e) {
            System.out.println("Could not read codes: " + e.getMessage());
            return;
        }
        if (codes.isEmpty()) {
            System.out.println("No trouble codes found");
            return;
        }
        for (TroubleCode code : codes) {
            System.out.println(code.code() + "  " + code.description());
        }
    }
}
