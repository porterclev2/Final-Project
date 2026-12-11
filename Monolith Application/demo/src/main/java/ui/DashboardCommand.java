package ui;

import java.util.List;
import java.util.Scanner;

import model.Reading;
import model.SensorType;
import monitor.ReadingListener;
import service.ObdAnalyticsFacade;

public class DashboardCommand implements MenuCommand, ReadingListener {
    private final ObdAnalyticsFacade facade;
    private final Scanner scanner;

    public DashboardCommand(ObdAnalyticsFacade facade, Scanner scanner) {
        this.facade = facade;
        this.scanner = scanner;
    }

    @Override
    public String label() {
        return "Dashboard";
    }

    @Override
    public void execute() {
        if (!facade.isConnected()) {
            System.out.println("Not connected. Choose Connect first");
            return;
        }
        System.out.println("Live dashboard. Press Enter to stop.");
        facade.addListener(this);
        scanner.nextLine();
        facade.removeListener(this);
    }

    @Override
    public void onReadings(List<Reading> readings) {
        StringBuilder line = new StringBuilder();
        for (SensorType sensor : SensorType.values()) {
            String label = switch (sensor) {
                case SPEED -> "Speed";
                case RPM -> "RPM";
                case COOLANT_TEMP -> "Coolant";
                case THROTTLE -> "Throttle";
                case FUEL_LEVEL -> "Fuel";
            };
            String value = "--";
            for (Reading reading : readings) {
                if (reading.sensor() == sensor) {
                    value = String.format("%.0f", reading.value());
                }
            }
            line.append(label).append(' ').append(value).append(' ').append(sensor.unit()).append("  ");
        }
        System.out.println(line.toString().trim());
    }

    @Override
    public void onDisconnected() {
        System.out.println("Disconnected");
    }
}
