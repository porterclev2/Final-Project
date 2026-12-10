package app;

import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Scanner;

import model.Reading;
import model.SensorType;
import model.Session;
import model.TroubleCode;
import monitor.ReadingListener;
import service.ObdAnalyticsFacade;
import storage.ImportResult;
import storage.InvalidFileException;

public class ObdApp {
    private static Scanner scanner;
    private static ObdAnalyticsFacade facade;

    public static void main(String[] args) {
        scanner = new Scanner(System.in);
        facade = new ObdAnalyticsFacade();
        while (true) {
            System.out.println();
            System.out.println("1. Connect");
            System.out.println("2. Dashboard");
            System.out.println("3. Start Recording");
            System.out.println("4. Stop Recording");
            System.out.println("5. Import CSV");
            System.out.println("6. Chart");
            System.out.println("7. Summary");
            System.out.println("8. Read Codes");
            System.out.println("0. Exit");
            System.out.print("Choose: ");
            String choice = scanner.hasNextLine() ? scanner.nextLine().trim() : "0";
            switch (choice) {
                case "1" -> connect();
                case "2" -> showDashboard();
                case "3" -> startRecording();
                case "4" -> stopRecording();
                case "5" -> importCsv();
                case "6" -> showChart();
                case "7" -> showSummary();
                case "8" -> readCodes();
                case "0" -> {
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
                    return;
                }
                default -> System.out.println("Invalid choice");
            }
        }
    }

    private static void connect() {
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

    private static void showDashboard() {
        if (!facade.isConnected()) {
            System.out.println("Not connected. Choose Connect first");
            return;
        }
        System.out.println("Live dashboard. Press Enter to stop.");
        ReadingListener dashboard = new ReadingListener() {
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
        };
        facade.addListener(dashboard);
        scanner.nextLine();
        facade.removeListener(dashboard);
    }

    private static void startRecording() {
        try {
            System.out.println("Recording session " + facade.startRecording());
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void stopRecording() {
        try {
            System.out.println("Saved " + facade.stopRecording() + " readings");
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void importCsv() {
        System.out.print("CSV file path: ");
        String input = scanner.nextLine().trim();
        ImportResult result;
        try {
            result = facade.importCsv(Path.of(input));
        } catch (InvalidFileException e) {
            System.out.println(e.getMessage());
            return;
        } catch (IOException | InvalidPathException e) {
            System.out.println("Could not read " + input);
            return;
        }
        System.out.println("Imported " + result.session().size() + " readings, skipped " + result.skippedRows() + " rows");
    }

    private static void showChart() {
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
        int width = Math.min(60, readings.size());
        int height = 10;
        double min = Double.MAX_VALUE;
        double max = -Double.MAX_VALUE;
        for (Reading reading : readings) {
            min = Math.min(min, reading.value());
            max = Math.max(max, reading.value());
        }
        char[][] grid = new char[height][width];
        for (char[] row : grid) {
            Arrays.fill(row, ' ');
        }
        for (int column = 0; column < width; column++) {
            double value = readings.get(column * readings.size() / width).value();
            int row = max == min ? 0 : (int) Math.round((value - min) / (max - min) * (height - 1));
            grid[height - 1 - row][column] = '*';
        }
        System.out.println(sensor.label() + " over time (" + readings.size() + " readings)");
        for (int row = 0; row < height; row++) {
            double label = max == min ? max : max - (max - min) * row / (height - 1);
            System.out.println(String.format("%8.1f |", label) + new String(grid[row]));
        }
        System.out.println("         +" + "-".repeat(width));
    }

    private static void showSummary() {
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

    private static void readCodes() {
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
