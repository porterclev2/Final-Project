package ui;

import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Scanner;

import model.Session;
import service.ObdAnalyticsFacade;

public class SummaryCommand implements MenuCommand {
    private final ObdAnalyticsFacade facade;
    private final Scanner scanner;

    public SummaryCommand(ObdAnalyticsFacade facade, Scanner scanner) {
        this.facade = facade;
        this.scanner = scanner;
    }

    @Override
    public String label() {
        return "Summary";
    }

    @Override
    public void execute() {
        List<Session> sessions = facade.listSessions();
        if (sessions.isEmpty()) {
            System.out.println("No sessions");
            return;
        }
        for (int i = 0; i < sessions.size(); i++) {
            System.out.println((i + 1) + ". " + sessions.get(i));
        }
        System.out.print("Session: ");
        Session session;
        try {
            session = sessions.get(Integer.parseInt(scanner.nextLine().trim()) - 1);
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            System.out.println("Invalid session");
            return;
        }
        Map<String, String> formats = Map.of("Duration", "%.0f s", "Distance", "%.2f km", "Average speed", "%.1f km/h",
                "Max speed", "%.1f km/h", "Max RPM", "%.0f rpm", "Max coolant", "%.0f C");
        System.out.println("Summary of " + session.getName());
        for (Map.Entry<String, OptionalDouble> result : facade.summarize(session).entrySet()) {
            OptionalDouble value = result.getValue();
            System.out.println(String.format("%-15s %s", result.getKey(), value.isPresent()
                    ? String.format(formats.getOrDefault(result.getKey(), "%.2f"), value.getAsDouble()) : "N/A"));
        }
    }
}
