package app;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Scanner;
import java.util.TreeMap;
import java.util.stream.Stream;

import model.Reading;
import model.SensorType;
import model.Session;
import obd.ConnectionFactory;
import obd.DtcDictionary;
import obd.Elm327Adapter;
import obd.ObdConnection;
import obd.VehicleDataSource;

public class ObdApp {
    private static Scanner scanner;
    private static ObdConnection connection;
    private static VehicleDataSource source;
    private static DtcDictionary dtcDictionary;
    private static List<Session> sessions;
    private static volatile Session recording;
    private static Thread recordThread;

    public static void main(String[] args) {
        scanner = new Scanner(System.in);
        connection = null;
        source = null;
        dtcDictionary = new DtcDictionary();
        sessions = Collections.synchronizedList(new ArrayList<>());
        recording = null;
        recordThread = null;
        loadSessions();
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
            if (!scanner.hasNextLine()) {
                if (recording != null) {
                    stopRecording();
                }
                disconnect();
                return;
            }
            switch (scanner.nextLine().trim()) {
                case "1" -> connect();
                case "2" -> showDashboard();
                case "3" -> startRecording();
                case "4" -> stopRecording();
                case "5" -> importCsv();
                case "6" -> showChart();
                case "7" -> showSummary();
                case "8" -> readCodes();
                case "0" -> {
                    if (recording != null) {
                        stopRecording();
                    }
                    disconnect();
                    System.out.println("Goodbye");
                    return;
                }
                default -> System.out.println("Invalid choice");
            }
        }
    }

    private static void connect() {
        System.out.println("Devices: " + String.join(", ", ConnectionFactory.scanDevices()));
        System.out.print("Device name (VEEPEAK or SIMULATED): ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            name = "VEEPEAK";
        }
        disconnect();
        try {
            connection = ConnectionFactory.create(name);
            source = new Elm327Adapter(connection);
            source.initialize();
            System.out.println("Connected to " + name);
        } catch (RuntimeException | LinkageError e) {
            System.out.println("No adapter found. Check ignition, adapter and that no phone is connected ("
                    + e.getMessage() + ")");
        }
    }

    private static void disconnect() {
        if (connection == null) {
            return;
        }
        try {
            connection.close();
        } catch (RuntimeException e) {
            System.out.println("Could not close connection: " + e.getMessage());
        }
        connection = null;
        source = null;
    }

    private static void showDashboard() {
        if (source == null) {
            System.out.println("Not connected. Choose Connect first");
            return;
        }
        System.out.println("Live dashboard. Press Enter to stop.");
        Thread dashboard = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                StringBuilder line = new StringBuilder();
                try {
                    for (SensorType sensor : SensorType.values()) {
                        OptionalDouble value = source.readSensor(sensor);
                        String label = switch (sensor) {
                            case SPEED -> "Speed";
                            case RPM -> "RPM";
                            case COOLANT_TEMP -> "Coolant";
                            case THROTTLE -> "Throttle";
                            case FUEL_LEVEL -> "Fuel";
                        };
                        line.append(label).append(' ')
                                .append(value.isPresent() ? String.format("%.0f", value.getAsDouble()) : "--")
                                .append(' ').append(sensor.unit()).append("  ");
                    }
                } catch (RuntimeException e) {
                    System.out.println("Disconnected");
                    return;
                }
                System.out.println(line.toString().trim());
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    return;
                }
            }
        });
        dashboard.setDaemon(true);
        dashboard.start();
        scanner.nextLine();
        dashboard.interrupt();
        try {
            dashboard.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void startRecording() {
        if (source == null) {
            System.out.println("Not connected. Choose Connect first");
            return;
        }
        if (recording != null) {
            System.out.println("Already recording");
            return;
        }
        Session session = new Session(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")),
                Instant.now());
        recording = session;
        recordThread = new Thread(() -> {
            while (recording == session) {
                Instant now = Instant.now();
                try {
                    for (SensorType sensor : SensorType.values()) {
                        OptionalDouble value = source.readSensor(sensor);
                        if (value.isPresent()) {
                            session.add(new Reading(now, sensor, value.getAsDouble()));
                        }
                    }
                } catch (RuntimeException e) {
                    if (recording != session) {
                        return;
                    }
                    recording = null;
                    sessions.add(session);
                    saveSession(session);
                    System.out.println("Disconnected, partial session saved (" + session.size() + " readings)");
                    return;
                }
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    return;
                }
            }
        });
        recordThread.setDaemon(true);
        recordThread.start();
        System.out.println("Recording session " + session.getName());
    }

    private static void stopRecording() {
        Session session = recording;
        if (session == null) {
            System.out.println("Not recording");
            return;
        }
        recording = null;
        recordThread.interrupt();
        try {
            recordThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        sessions.add(session);
        saveSession(session);
        System.out.println("Saved " + session.size() + " readings");
    }

    private static void importCsv() {
        System.out.print("CSV file path: ");
        String input = scanner.nextLine().trim();
        Path file;
        List<String> lines;
        try {
            file = Path.of(input);
            lines = Files.readAllLines(file);
        } catch (IOException | InvalidPathException e) {
            System.out.println("Could not read " + input);
            return;
        }
        String[] header = lines.isEmpty() ? new String[0] : lines.get(0).split(",");
        int timeColumn = -1;
        for (int i = 0; i < header.length; i++) {
            header[i] = header[i].trim();
            if (header[i].equals("timestamp")) {
                timeColumn = i;
            }
        }
        if (timeColumn < 0) {
            System.out.println("Missing column: timestamp");
            return;
        }
        List<Reading> readings = new ArrayList<>();
        int skipped = 0;
        for (String line : lines.subList(1, lines.size())) {
            if (line.isBlank()) {
                continue;
            }
            String[] cells = line.split(",", -1);
            if (cells.length != header.length) {
                skipped++;
                continue;
            }
            List<Reading> row = new ArrayList<>();
            try {
                Instant time = Instant.ofEpochMilli(Long.parseLong(cells[timeColumn].trim()));
                for (int i = 0; i < header.length; i++) {
                    if (i == timeColumn || cells[i].isBlank()) {
                        continue;
                    }
                    for (SensorType sensor : SensorType.values()) {
                        if (sensor.label().equals(header[i])) {
                            row.add(new Reading(time, sensor, Double.parseDouble(cells[i].trim())));
                        }
                    }
                }
            } catch (NumberFormatException e) {
                skipped++;
                continue;
            }
            readings.addAll(row);
        }
        String fileName = file.getFileName().toString();
        Session session = new Session(fileName.endsWith(".csv") ? fileName.substring(0, fileName.length() - 4) : fileName,
                readings.isEmpty() ? Instant.now() : readings.get(0).timestamp());
        for (Reading reading : readings) {
            session.add(reading);
        }
        sessions.add(session);
        saveSession(session);
        System.out.println("Imported " + session.size() + " readings, skipped " + skipped + " rows");
    }

    private static void saveSession(Session session) {
        Path dir = Path.of(System.getProperty("obd.sessions.dir", "sessions"));
        Map<Long, Map<SensorType, Double>> rows = new TreeMap<>();
        for (Reading reading : session.getReadings()) {
            rows.computeIfAbsent(reading.timestamp().toEpochMilli(), t -> new HashMap<>())
                    .put(reading.sensor(), reading.value());
        }
        StringBuilder header = new StringBuilder("timestamp");
        for (SensorType sensor : SensorType.values()) {
            header.append(',').append(sensor.label());
        }
        List<String> lines = new ArrayList<>();
        lines.add(header.toString());
        for (Map.Entry<Long, Map<SensorType, Double>> row : rows.entrySet()) {
            StringBuilder line = new StringBuilder(String.valueOf(row.getKey()));
            for (SensorType sensor : SensorType.values()) {
                Double value = row.getValue().get(sensor);
                line.append(',').append(value == null ? "" : String.valueOf(value));
            }
            lines.add(line.toString());
        }
        try {
            Files.createDirectories(dir);
            Files.write(dir.resolve(session.getName() + ".csv"), lines);
        } catch (IOException e) {
            System.out.println("Could not save session: " + e.getMessage());
        }
    }

    private static void loadSessions() {
        Path dir = Path.of(System.getProperty("obd.sessions.dir", "sessions"));
        if (!Files.isDirectory(dir)) {
            return;
        }
        List<Path> files;
        try (Stream<Path> listing = Files.list(dir)) {
            files = listing.filter(p -> p.toString().endsWith(".csv")).sorted().toList();
        } catch (IOException e) {
            System.out.println("Could not load sessions: " + e.getMessage());
            return;
        }
        for (Path file : files) {
            List<String> lines;
            try {
                lines = Files.readAllLines(file);
            } catch (IOException e) {
                continue;
            }
            if (lines.isEmpty()) {
                continue;
            }
            String[] header = lines.get(0).split(",");
            int timeColumn = Arrays.asList(header).indexOf("timestamp");
            if (timeColumn < 0) {
                continue;
            }
            List<Reading> readings = new ArrayList<>();
            for (String line : lines.subList(1, lines.size())) {
                String[] cells = line.split(",", -1);
                if (cells.length != header.length) {
                    continue;
                }
                List<Reading> row = new ArrayList<>();
                try {
                    Instant time = Instant.ofEpochMilli(Long.parseLong(cells[timeColumn].trim()));
                    for (int i = 0; i < header.length; i++) {
                        if (i == timeColumn || cells[i].isBlank()) {
                            continue;
                        }
                        for (SensorType sensor : SensorType.values()) {
                            if (sensor.label().equals(header[i].trim())) {
                                row.add(new Reading(time, sensor, Double.parseDouble(cells[i].trim())));
                            }
                        }
                    }
                } catch (NumberFormatException e) {
                    continue;
                }
                readings.addAll(row);
            }
            String fileName = file.getFileName().toString();
            Session session = new Session(fileName.substring(0, fileName.length() - 4),
                    readings.isEmpty() ? Instant.now() : readings.get(0).timestamp());
            for (Reading reading : readings) {
                session.add(reading);
            }
            sessions.add(session);
        }
    }

    private static void showChart() {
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
        List<Reading> readings = session.readingsFor(sensor);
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
        long first = Long.MAX_VALUE;
        long last = Long.MIN_VALUE;
        double distance = 0;
        double speedTotal = 0;
        int speedCount = 0;
        double maxSpeed = Double.NaN;
        double maxRpm = Double.NaN;
        double maxCoolant = Double.NaN;
        Reading previousSpeed = null;
        for (Reading reading : session.getReadings()) {
            long time = reading.timestamp().toEpochMilli();
            first = Math.min(first, time);
            last = Math.max(last, time);
            if (reading.sensor() == SensorType.SPEED) {
                if (previousSpeed != null) {
                    distance += previousSpeed.value() * (time - previousSpeed.timestamp().toEpochMilli()) / 3_600_000.0;
                }
                previousSpeed = reading;
                speedTotal += reading.value();
                speedCount++;
                maxSpeed = Double.isNaN(maxSpeed) ? reading.value() : Math.max(maxSpeed, reading.value());
            } else if (reading.sensor() == SensorType.RPM) {
                maxRpm = Double.isNaN(maxRpm) ? reading.value() : Math.max(maxRpm, reading.value());
            } else if (reading.sensor() == SensorType.COOLANT_TEMP) {
                maxCoolant = Double.isNaN(maxCoolant) ? reading.value() : Math.max(maxCoolant, reading.value());
            }
        }
        System.out.println("Summary of " + session.getName());
        System.out.println(String.format("%-15s %s", "Duration",
                session.size() == 0 ? "N/A" : String.format("%.0f s", (last - first) / 1000.0)));
        System.out.println(String.format("%-15s %s", "Distance",
                speedCount == 0 ? "N/A" : String.format("%.2f km", distance)));
        System.out.println(String.format("%-15s %s", "Average speed",
                speedCount == 0 ? "N/A" : String.format("%.1f km/h", speedTotal / speedCount)));
        System.out.println(String.format("%-15s %s", "Max speed",
                Double.isNaN(maxSpeed) ? "N/A" : String.format("%.1f km/h", maxSpeed)));
        System.out.println(String.format("%-15s %s", "Max RPM",
                Double.isNaN(maxRpm) ? "N/A" : String.format("%.0f rpm", maxRpm)));
        System.out.println(String.format("%-15s %s", "Max coolant",
                Double.isNaN(maxCoolant) ? "N/A" : String.format("%.0f C", maxCoolant)));
    }

    private static void readCodes() {
        if (source == null) {
            System.out.println("Not connected. Choose Connect first");
            return;
        }
        List<String> codes;
        try {
            codes = source.readTroubleCodes();
        } catch (RuntimeException e) {
            System.out.println("Could not read codes: " + e.getMessage());
            return;
        }
        if (codes.isEmpty()) {
            System.out.println("No trouble codes found");
            return;
        }
        for (String code : codes) {
            System.out.println(code + "  " + dtcDictionary.describe(code));
        }
    }
}
