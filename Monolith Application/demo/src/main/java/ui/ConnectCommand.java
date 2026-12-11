package ui;

import java.util.Scanner;

import service.ObdAnalyticsFacade;

public class ConnectCommand implements MenuCommand {
    private final ObdAnalyticsFacade facade;
    private final Scanner scanner;

    public ConnectCommand(ObdAnalyticsFacade facade, Scanner scanner) {
        this.facade = facade;
        this.scanner = scanner;
    }

    @Override
    public String label() {
        return "Connect";
    }

    @Override
    public void execute() {
        System.out.println("Devices: " + String.join(", ", facade.scanDevices()));
        System.out.print("Device name (VEEPEAK or SIMULATED): ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            name = "VEEPEAK";
        }
        try {
            facade.connect(name);
            System.out.println("Connected to " + name);
        } catch (RuntimeException | LinkageError e) {
            System.out.println("No adapter found. Check ignition, adapter and that no phone is connected ("
                    + e.getMessage() + ")");
        }
    }
}
