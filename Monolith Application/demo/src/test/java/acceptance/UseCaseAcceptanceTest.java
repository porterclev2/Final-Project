package acceptance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class UseCaseAcceptanceTest {

    @TempDir
    Path tempDir;

    AppRunner app;

    @AfterEach
    public void closeApp() throws Exception {
        if (app != null) {
            app.close();
        }
    }

    private Path sessionsDir() {
        return tempDir.resolve("sessions");
    }

    private Path writeCsv(String name, String... lines) throws IOException {
        Path file = tempDir.resolve(name);
        Files.write(file, List.of(lines));
        return file;
    }

    private List<Path> savedSessions() throws IOException {
        try (Stream<Path> files = Files.list(sessionsDir())) {
            return files.toList();
        }
    }

    @Test
    public void testUc001ConnectToSimulatedAdapter() throws Exception {
        app = new AppRunner(sessionsDir());
        app.send("1");
        app.waitFor("Device name (VEEPEAK or SIMULATED): ");
        app.send("SIMULATED");
        app.waitFor("Connected to SIMULATED");
    }

    @Test
    public void testUc002RecordLiveSensorData() throws Exception {
        app = new AppRunner(sessionsDir());
        app.connectSimulated();
        app.send("3");
        app.waitFor("Recording session ");
        Thread.sleep(2500);
        app.send("4");
        Matcher saved = Pattern.compile("Saved (\\d+) readings").matcher(app.waitFor(" readings"));
        assertTrue(saved.find());
        int count = Integer.parseInt(saved.group(1));
        assertTrue(count >= 10, "expected at least two seconds of readings but got " + count);

        List<Path> files = savedSessions();
        assertEquals(1, files.size());
        List<String> lines = Files.readAllLines(files.get(0));
        assertEquals("timestamp,speed,rpm,coolant,throttle,fuel", lines.get(0));
        assertTrue(lines.size() >= 3);
    }

    @Test
    public void testUc003ViewLiveDashboard() throws Exception {
        app = new AppRunner(sessionsDir());
        app.connectSimulated();
        app.send("2");
        app.waitFor("Press Enter to stop.");
        String line = app.waitFor("Fuel 62 %");
        assertTrue(line.contains("Speed "));
        assertTrue(line.contains(" km/h"));
        assertTrue(line.contains("RPM "));
        assertTrue(line.contains("Coolant 90 C"));
        assertTrue(line.contains("Throttle "));
        app.send("");
        app.waitFor("Choose: ");
    }

    @Test
    public void testUc004ImportLogFile() throws Exception {
        Path file = writeCsv("trip.csv",
                "timestamp,speed,rpm",
                "0,30,1500",
                "1000,40,abc",
                "2000,50,2500");
        app = new AppRunner(sessionsDir());
        app.send("5");
        app.waitFor("CSV file path: ");
        app.send(file.toString());
        app.waitFor("Imported 4 readings, skipped 1 rows");
        assertTrue(Files.exists(sessionsDir().resolve("trip.csv")));
    }

    @Test
    public void testUc004ImportRejectsFileWithoutTimestamp() throws Exception {
        Path file = writeCsv("bad.csv", "time,speed", "0,30");
        app = new AppRunner(sessionsDir());
        app.send("5");
        app.waitFor("CSV file path: ");
        app.send(file.toString());
        app.waitFor("Missing column: timestamp");
    }

    @Test
    public void testUc005ViewSensorHistoryChart() throws Exception {
        Path file = writeCsv("trip.csv",
                "timestamp,speed,rpm",
                "0,10,1000",
                "1000,20,2000",
                "2000,30,3000");
        app = new AppRunner(sessionsDir());
        app.importFile(file);
        app.send("6");
        app.waitFor("1. trip (6 readings)");
        app.waitFor("Session: ");
        app.send("1");
        app.waitFor("1. speed");
        app.waitFor("2. rpm");
        app.waitFor("Sensor: ");
        app.send("1");
        app.waitFor("speed over time (3 readings)");
        String chart = app.waitFor("+---");
        assertTrue(chart.contains("30.0 |"));
        assertTrue(chart.contains("10.0 |"));
        assertTrue(chart.contains("*"));
    }

    @Test
    public void testUc005ShowsNoDataForEmptySession() throws Exception {
        Path file = writeCsv("empty.csv", "timestamp,speed");
        app = new AppRunner(sessionsDir());
        app.importFile(file);
        app.send("6");
        app.waitFor("Session: ");
        app.send("1");
        app.waitFor("No data");
    }

    @Test
    public void testUc006ViewTripSummary() throws Exception {
        Path file = writeCsv("trip.csv",
                "timestamp,speed,rpm,coolant",
                "0,36,1000,80",
                "1000,36,3000,90",
                "2000,36,2000,85",
                "3000,72,1500,88");
        app = new AppRunner(sessionsDir());
        app.importFile(file);
        app.send("7");
        app.waitFor("Session: ");
        app.send("1");
        app.waitFor("Summary of trip");
        String table = app.waitFor("Choose: ");
        assertTrue(table.contains(row("Duration", "3 s")));
        assertTrue(table.contains(row("Distance", "0.03 km")));
        assertTrue(table.contains(row("Average speed", "45.0 km/h")));
        assertTrue(table.contains(row("Max speed", "72.0 km/h")));
        assertTrue(table.contains(row("Max RPM", "3000 rpm")));
        assertTrue(table.contains(row("Max coolant", "90 C")));
    }

    private String row(String label, String value) {
        return String.format("%-15s %s", label, value);
    }

    @Test
    public void testUc006ShowsNotAvailableForMissingSensors() throws Exception {
        Path file = writeCsv("trip.csv", "timestamp,speed", "0,36", "1000,36");
        app = new AppRunner(sessionsDir());
        app.importFile(file);
        app.send("7");
        app.waitFor("Session: ");
        app.send("1");
        app.waitFor(row("Max RPM", "N/A"));
        app.waitFor(row("Max coolant", "N/A"));
    }

    @Test
    public void testUc007ReadDiagnosticTroubleCodes() throws Exception {
        app = new AppRunner(sessionsDir());
        app.connectSimulated();
        app.send("8");
        app.waitFor("P0301  Cylinder 1 misfire detected");
        app.waitFor("P0420  Catalyst system efficiency below threshold (bank 1)");
    }

    @Test
    public void testSavedSessionsAreAvailableAfterRestart() throws Exception {
        Path file = writeCsv("trip.csv", "timestamp,speed", "0,36", "1000,40");
        app = new AppRunner(sessionsDir());
        app.importFile(file);
        app.close();

        app = new AppRunner(sessionsDir());
        app.send("6");
        app.waitFor("1. trip (2 readings)");
    }
}
