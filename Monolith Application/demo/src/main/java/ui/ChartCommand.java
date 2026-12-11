package ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import model.Reading;
import model.SensorType;
import model.Session;
import service.ObdAnalyticsFacade;

public class ChartCommand implements MenuCommand {
    private final ObdAnalyticsFacade facade;
    private final Scanner scanner;

    public ChartCommand(ObdAnalyticsFacade facade, Scanner scanner) {
        this.facade = facade;
        this.scanner = scanner;
    }

    @Override
    public String label() {
        return "Chart";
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
        List<SensorType> sensors = new ArrayList<>(session.sensors());
        if (sensors.isEmpty()) {
            System.out.println("No data");
            return;
        }
        for (int i = 0; i < sensors.size(); i++) {
            System.out.println((i + 1) + ". " + sensors.get(i).label());
        }
        System.out.print("Sensor: ");
        SensorType sensor;
        try {
            sensor = sensors.get(Integer.parseInt(scanner.nextLine().trim()) - 1);
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            System.out.println("Invalid sensor");
            return;
        }
        List<Reading> readings = facade.readingsFor(session, sensor);
        System.out.println(sensor.label() + " over time (" + readings.size() + " readings)");
        System.out.println(new AsciiChart().render(readings));
    }
}
