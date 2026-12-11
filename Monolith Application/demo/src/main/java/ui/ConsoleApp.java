package ui;

import java.util.Scanner;

import service.ObdAnalyticsFacade;

public class ConsoleApp {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ObdAnalyticsFacade facade = new ObdAnalyticsFacade();
        Menu menu = new Menu(scanner);
        menu.register("1", new ConnectCommand(facade, scanner));
        menu.register("2", new DashboardCommand(facade, scanner));
        menu.register("3", new StartRecordingCommand(facade));
        menu.register("4", new StopRecordingCommand(facade));
        menu.register("5", new ImportCommand(facade, scanner));
        menu.register("6", new ChartCommand(facade, scanner));
        menu.register("7", new SummaryCommand(facade, scanner));
        menu.register("8", new ReadCodesCommand(facade));
        menu.run();
        try {
            System.out.println("Saved " + facade.stopRecording() + " readings");
        } catch (IllegalStateException e) {
        }
        try {
            facade.disconnect();
        } catch (RuntimeException e) {
            System.out.println("Could not close connection: " + e.getMessage());
        }
        System.out.println("Goodbye");
    }
}
