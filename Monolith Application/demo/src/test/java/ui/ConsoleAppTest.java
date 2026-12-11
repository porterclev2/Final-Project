package ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import acceptance.AppRunner;

public class ConsoleAppTest {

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

    private int savedCount(String output) {
        Matcher saved = Pattern.compile("Saved (\\d+)").matcher(output);
        assertTrue(saved.find(), output);
        return Integer.parseInt(saved.group(1));
    }

    private AppRunner start() throws Exception {
        app = new AppRunner(sessionsDir());
        return app;
    }

    @Test
    public void testMainShowsMenu() throws Exception {
        start();
        String menu = app.output();
        for (String option : List.of("1. Connect", "2. Dashboard", "3. Start Recording", "4. Stop Recording",
                "5. Import CSV", "6. Chart", "7. Summary", "8. Read Codes", "0. Exit")) {
            assertTrue(menu.contains(option), "menu is missing " + option);
        }
    }

    @Test
    public void testMainExitsOnZero() throws Exception {
        start();
        app.send("0");
        app.waitFor("Goodbye");
        app.join();
        assertFalse(app.isRunning());
    }

    @Test
    public void testMainRejectsInvalidChoice() throws Exception {
        start();
        app.send("9");
        app.waitFor("Invalid choice");
    }

    @Test
    public void testConnectSimulated() throws Exception {
        start();
        app.send("1");
        app.waitFor("Device name (VEEPEAK or SIMULATED): ");
        app.send("simulated");
        app.waitFor("Connected to simulated");
    }

    @Test
    public void testConnectListsDevices() throws Exception {
        start();
        app.send("1");
        String seen = app.waitFor("Device name (VEEPEAK or SIMULATED): ");
        String devices = seen.substring(seen.indexOf("Devices: ")).lines().findFirst().orElse("");
        assertTrue(devices.endsWith("SIMULATED"), devices);
    }

    @Test
    public void testConnectAgainReplacesConnection() throws Exception {
        start();
        app.connectSimulated();
        app.connectSimulated();
        app.send("2");
        app.waitFor("Speed ");
        app.send("");
        app.waitFor("Choose: ");
    }

    @Test
    public void testExitClosesConnection() throws Exception {
        start();
        app.connectSimulated();
        app.send("0");
        app.waitFor("Goodbye");
        app.join();
        assertFalse(app.output().contains("Could not close connection"));
    }

    @Test
    public void testShowDashboardRequiresConnection() throws Exception {
        start();
        app.send("2");
        app.waitFor("Not connected. Choose Connect first");
    }

    @Test
    public void testShowDashboardStopsOnEnter() throws Exception {
        start();
        app.connectSimulated();
        app.send("2");
        app.waitFor("Speed ");
        app.send("");
        app.waitFor("Choose: ");
        app.send("9");
        app.waitFor("Invalid choice");
    }

    @Test
    public void testStartRecordingRequiresConnection() throws Exception {
        start();
        app.send("3");
        app.waitFor("Not connected. Choose Connect first");
    }

    @Test
    public void testStartRecordingTwice() throws Exception {
        start();
        app.connectSimulated();
        app.send("3");
        app.waitFor("Recording session ");
        app.send("3");
        app.waitFor("Already recording");
    }

    @Test
    public void testStopRecordingWhenNotRecording() throws Exception {
        start();
        app.send("4");
        app.waitFor("Not recording");
    }

    @Test
    public void testStopRecordingSavesSession() throws Exception {
        start();
        app.connectSimulated();
        app.send("3");
        app.waitFor("Recording session ");
        Thread.sleep(1200);
        app.send("4");
        int count = savedCount(app.waitFor(" readings"));
        assertTrue(count >= 5 && count % 5 == 0, "saved " + count + " readings");
        assertEquals(1, Files.list(sessionsDir()).count());
    }

    @Test
    public void testExitWhileRecordingSavesSession() throws Exception {
        start();
        app.connectSimulated();
        app.send("3");
        app.waitFor("Recording session ");
        Thread.sleep(1200);
        app.send("0");
        int count = savedCount(app.waitFor(" readings"));
        assertTrue(count >= 5 && count % 5 == 0, "saved " + count + " readings");
        app.waitFor("Goodbye");
        assertEquals(1, Files.list(sessionsDir()).count());
    }

    @Test
    public void testRecordedSessionIsListedRightAway() throws Exception {
        start();
        app.connectSimulated();
        app.send("3");
        String name = app.waitFor(System.lineSeparator()).strip().replace("Recording session ", "");
        Thread.sleep(1200);
        app.send("4");
        int count = savedCount(app.waitFor(" readings"));
        app.waitFor("Choose: ");
        app.send("6");
        app.waitFor("1. " + name + " (" + count + " readings)");
    }

    @Test
    public void testStopRecordingTwiceSavesOnce() throws Exception {
        start();
        app.connectSimulated();
        app.send("3");
        app.waitFor("Recording session ");
        app.send("4");
        app.waitFor("Saved ");
        app.send("4");
        app.waitFor("Not recording");
    }

    @Test
    public void testImportCsvUnreadableFile() throws Exception {
        start();
        app.send("5");
        app.waitFor("CSV file path: ");
        app.send(tempDir.resolve("missing.csv").toString());
        app.waitFor("Could not read ");
    }

    @Test
    public void testImportCsvEmptyFile() throws Exception {
        Path file = tempDir.resolve("empty.csv");
        Files.write(file, List.of());
        start();
        app.send("5");
        app.waitFor("CSV file path: ");
        app.send(file.toString());
        app.waitFor("Missing column: timestamp");
    }

    @Test
    public void testImportCsvSkipsBlankLinesAndWrongColumnCounts() throws Exception {
        Path file = tempDir.resolve("trip.csv");
        Files.write(file, List.of("timestamp,speed,oil", "0,30,5", "", "1000,40", "2000,,7"));
        start();
        app.send("5");
        app.waitFor("CSV file path: ");
        app.send(file.toString());
        app.waitFor("Imported 1 readings, skipped 1 rows");
    }

    @Test
    public void testSaveSessionWritesOneRowPerTimestamp() throws Exception {
        Path file = tempDir.resolve("trip.csv");
        Files.write(file, List.of("rpm,timestamp,speed", "1500,0,30", "2000,1000,40"));
        start();
        app.importFile(file);
        assertEquals(List.of("timestamp,speed,rpm,coolant,throttle,fuel", "0,30.0,1500.0,,,", "1000,40.0,2000.0,,,"),
                Files.readAllLines(sessionsDir().resolve("trip.csv")));
    }

    @Test
    public void testLoadSessionsSkipsInvalidFiles() throws Exception {
        Files.createDirectories(sessionsDir());
        Files.write(sessionsDir().resolve("a.csv"), List.of("timestamp,speed", "0,30", "bad,40", "1000"));
        Files.write(sessionsDir().resolve("b.csv"), List.of("time,speed", "0,30"));
        Files.write(sessionsDir().resolve("c.csv"), List.of());
        Files.write(sessionsDir().resolve("notes.txt"), List.of("timestamp,speed", "0,30"));
        start();
        app.send("6");
        app.waitFor("1. a (1 readings)");
        assertEquals("Session:", app.waitFor("Session: ").strip());
    }

    @Test
    public void testShowChartWithNoSessions() throws Exception {
        start();
        app.send("6");
        app.waitFor("No sessions");
    }

    @Test
    public void testShowChartInvalidSession() throws Exception {
        Path file = tempDir.resolve("trip.csv");
        Files.write(file, List.of("timestamp,speed", "0,30"));
        start();
        app.importFile(file);
        app.send("6");
        app.waitFor("Session: ");
        app.send("5");
        app.waitFor("Invalid session");
    }

    @Test
    public void testShowChartInvalidSensor() throws Exception {
        Path file = tempDir.resolve("trip.csv");
        Files.write(file, List.of("timestamp,speed", "0,30"));
        start();
        app.importFile(file);
        app.send("6");
        app.waitFor("Session: ");
        app.send("1");
        app.waitFor("Sensor: ");
        app.send("x");
        app.waitFor("Invalid sensor");
    }

    @Test
    public void testShowChartWithConstantValues() throws Exception {
        Path file = tempDir.resolve("flat.csv");
        Files.write(file, List.of("timestamp,coolant", "0,90", "1000,90"));
        start();
        app.importFile(file);
        app.send("6");
        app.waitFor("Session: ");
        app.send("1");
        app.waitFor("Sensor: ");
        app.send("1");
        app.waitFor("coolant over time (2 readings)");
        app.waitFor("90.0 |**");
    }

    @Test
    public void testShowSummaryWithNoSessions() throws Exception {
        start();
        app.send("7");
        app.waitFor("No sessions");
    }

    @Test
    public void testShowSummaryInvalidSession() throws Exception {
        Path file = tempDir.resolve("trip.csv");
        Files.write(file, List.of("timestamp,speed", "0,30"));
        start();
        app.importFile(file);
        app.send("7");
        app.waitFor("Session: ");
        app.send("0");
        app.waitFor("Invalid session");
    }

    @Test
    public void testShowSummaryOfEmptySession() throws Exception {
        Path file = tempDir.resolve("empty.csv");
        Files.write(file, List.of("timestamp,speed"));
        start();
        app.importFile(file);
        app.send("7");
        app.waitFor("Session: ");
        app.send("1");
        app.waitFor(String.format("%-15s %s", "Duration", "N/A"));
        app.waitFor(String.format("%-15s %s", "Distance", "N/A"));
        app.waitFor(String.format("%-15s %s", "Average speed", "N/A"));
        app.waitFor(String.format("%-15s %s", "Max speed", "N/A"));
    }

    @Test
    public void testReadCodesRequiresConnection() throws Exception {
        start();
        app.send("8");
        app.waitFor("Not connected. Choose Connect first");
    }

    @Test
    public void testReadCodesSimulated() throws Exception {
        start();
        app.connectSimulated();
        app.send("8");
        app.waitFor("P0301  Cylinder 1 misfire detected");
    }
}
