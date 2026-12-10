package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import model.Reading;
import model.SensorType;
import model.Session;
import model.TroubleCode;
import monitor.ReadingListener;
import obd.ConnectionFactory;
import storage.ImportResult;
import storage.InvalidFileException;

public class ObdAnalyticsFacadeTest {

    @TempDir
    Path directory;

    String previousDirectory;
    ObdAnalyticsFacade facade;

    @BeforeEach
    public void setUp() {
        previousDirectory = System.getProperty("obd.sessions.dir");
        System.setProperty("obd.sessions.dir", directory.toString());
        facade = new ObdAnalyticsFacade();
    }

    @AfterEach
    public void tearDown() {
        facade.disconnect();
        if (previousDirectory == null) {
            System.clearProperty("obd.sessions.dir");
        } else {
            System.setProperty("obd.sessions.dir", previousDirectory);
        }
    }

    private String captureOutput(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out, true));
        try {
            action.run();
        } finally {
            System.setOut(original);
        }
        return out.toString();
    }

    private static class LatchListener implements ReadingListener {
        CountDownLatch batches = new CountDownLatch(1);

        @Override
        public void onReadings(List<Reading> readings) {
            batches.countDown();
        }

        @Override
        public void onDisconnected() {
        }
    }

    private Session sessionWithSpeed() {
        Session session = new Session("trip", Instant.ofEpochMilli(0));
        session.add(new Reading(Instant.ofEpochMilli(0), SensorType.SPEED, 36));
        session.add(new Reading(Instant.ofEpochMilli(1000), SensorType.RPM, 2000));
        session.add(new Reading(Instant.ofEpochMilli(1000), SensorType.SPEED, 72));
        return session;
    }

    @Test
    public void testConstructorStartsDisconnectedWithNoSessions() {
        assertFalse(facade.isConnected());
        assertTrue(facade.listSessions().isEmpty());
    }

    @Test
    public void testScanDevicesIncludesSimulated() {
        assertTrue(facade.scanDevices().contains(ConnectionFactory.SIMULATED));
    }

    @Test
    public void testConnectSimulated() {
        facade.connect(ConnectionFactory.SIMULATED);
        assertTrue(facade.isConnected());
    }

    @Test
    public void testConnectUnknownDeviceThrowsAndStaysDisconnected() {
        assertThrows(RuntimeException.class, () -> facade.connect("NO-SUCH-ADAPTER"));
        assertFalse(facade.isConnected());
    }

    @Test
    public void testConnectAgainReplacesConnection() {
        facade.connect(ConnectionFactory.SIMULATED);
        facade.connect(ConnectionFactory.SIMULATED);
        assertTrue(facade.isConnected());
    }

    @Test
    public void testAddListenerReceivesReadings() throws InterruptedException {
        facade.connect(ConnectionFactory.SIMULATED);
        LatchListener listener = new LatchListener();
        facade.addListener(listener);
        assertTrue(listener.batches.await(3, TimeUnit.SECONDS));
        facade.removeListener(listener);
    }

    @Test
    public void testAddListenerNotConnectedThrows() {
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> facade.addListener(new LatchListener()));
        assertEquals("Not connected. Choose Connect first", e.getMessage());
    }

    @Test
    public void testRemoveListenerStopsReadings() throws InterruptedException {
        facade.connect(ConnectionFactory.SIMULATED);
        LatchListener listener = new LatchListener();
        listener.batches = new CountDownLatch(2);
        facade.addListener(listener);
        facade.removeListener(listener);
        assertFalse(listener.batches.await(1500, TimeUnit.MILLISECONDS));
    }

    @Test
    public void testRemoveListenerNotConnectedDoesNothing() {
        facade.removeListener(new LatchListener());
        assertFalse(facade.isConnected());
    }

    @Test
    public void testStartRecordingReturnsSessionNameWithoutPrinting() {
        facade.connect(ConnectionFactory.SIMULATED);
        String[] name = new String[1];
        String output = captureOutput(() -> name[0] = facade.startRecording());
        assertTrue(name[0].matches("\\d{4}-\\d{2}-\\d{2}_\\d{2}-\\d{2}-\\d{2}"), name[0]);
        assertEquals("", output);
        facade.stopRecording();
        assertEquals(name[0], facade.listSessions().get(0).getName());
    }

    @Test
    public void testDisconnect() {
        facade.connect(ConnectionFactory.SIMULATED);
        facade.disconnect();
        assertFalse(facade.isConnected());
        assertThrows(IllegalStateException.class, facade::startRecording);
        assertThrows(IllegalStateException.class, facade::readTroubleCodes);
    }

    @Test
    public void testDisconnectStopsReadings() throws InterruptedException {
        facade.connect(ConnectionFactory.SIMULATED);
        LatchListener listener = new LatchListener();
        listener.batches = new CountDownLatch(2);
        facade.addListener(listener);
        facade.disconnect();
        assertFalse(listener.batches.await(1500, TimeUnit.MILLISECONDS));
    }

    @Test
    public void testDisconnectWhenNotConnectedDoesNothing() {
        facade.disconnect();
        facade.disconnect();
        assertFalse(facade.isConnected());
    }

    @Test
    public void testConnectFailureAfterConnectLeavesDisconnected() {
        facade.connect(ConnectionFactory.SIMULATED);
        assertThrows(RuntimeException.class, () -> facade.connect("NO-SUCH-ADAPTER"));
        assertFalse(facade.isConnected());
    }

    @Test
    public void testStartRecordingNotConnectedThrows() {
        IllegalStateException e = assertThrows(IllegalStateException.class, facade::startRecording);
        assertEquals("Not connected. Choose Connect first", e.getMessage());
    }

    @Test
    public void testStartRecordingTwiceThrows() {
        facade.connect(ConnectionFactory.SIMULATED);
        facade.startRecording();
        IllegalStateException e = assertThrows(IllegalStateException.class, facade::startRecording);
        assertEquals("Already recording", e.getMessage());
        facade.stopRecording();
    }

    @Test
    public void testStopRecordingSavesSession() throws InterruptedException {
        facade.connect(ConnectionFactory.SIMULATED);
        facade.startRecording();
        Thread.sleep(1200);
        int count = facade.stopRecording();
        assertTrue(count > 0);
        assertEquals(1, facade.listSessions().size());
        assertEquals(count, facade.listSessions().get(0).size());
    }

    @Test
    public void testStopRecordingNotRecordingThrows() {
        IllegalStateException e = assertThrows(IllegalStateException.class, facade::stopRecording);
        assertEquals("Not recording", e.getMessage());
    }

    @Test
    public void testStopRecordingTwiceThrows() {
        facade.connect(ConnectionFactory.SIMULATED);
        facade.startRecording();
        facade.stopRecording();
        assertThrows(IllegalStateException.class, facade::stopRecording);
        assertEquals(1, facade.listSessions().size());
    }

    @Test
    public void testImportCsvSavesSession() throws IOException {
        Path file = directory.resolve("drive.csv");
        Files.write(file, List.of("timestamp,speed", "1000,60", "bad,61"));
        ImportResult result = facade.importCsv(file);
        assertEquals(1, result.session().size());
        assertEquals(1, result.skippedRows());
        assertEquals(List.of(result.session()), facade.listSessions());
    }

    @Test
    public void testImportCsvInvalidFileThrows() throws IOException {
        Path file = directory.resolve("bad.csv");
        Files.write(file, List.of("time,speed", "1000,60"));
        assertThrows(InvalidFileException.class, () -> facade.importCsv(file));
        assertTrue(facade.listSessions().isEmpty());
    }

    @Test
    public void testListSessionsLoadsSavedFiles() throws IOException {
        Files.write(directory.resolve("old.csv"), List.of("timestamp,speed", "1000,60"));
        System.setProperty("obd.sessions.dir", Files.createDirectory(directory.resolve("other")).toString());
        new ObdAnalyticsFacade();
        System.setProperty("obd.sessions.dir", directory.toString());
        List<Session> sessions = new ObdAnalyticsFacade().listSessions();
        assertEquals(1, sessions.size());
        assertEquals("old", sessions.get(0).getName());
    }

    @Test
    public void testReadingsFor() {
        Session session = sessionWithSpeed();
        List<Reading> speeds = facade.readingsFor(session, SensorType.SPEED);
        assertEquals(2, speeds.size());
        assertEquals(72.0, speeds.get(1).value());
        assertTrue(facade.readingsFor(session, SensorType.FUEL_LEVEL).isEmpty());
    }

    @Test
    public void testSummarize() {
        Map<String, OptionalDouble> summary = facade.summarize(sessionWithSpeed());
        assertEquals(1.0, summary.get("Duration").getAsDouble());
        assertEquals(54.0, summary.get("Average speed").getAsDouble());
        assertEquals(2000.0, summary.get("Max RPM").getAsDouble());
        assertTrue(summary.get("Max coolant").isEmpty());
    }

    @Test
    public void testReadTroubleCodes() {
        facade.connect(ConnectionFactory.SIMULATED);
        assertEquals(List.of(new TroubleCode("P0301", "Cylinder 1 misfire detected"),
                new TroubleCode("P0420", "Catalyst system efficiency below threshold (bank 1)")),
                facade.readTroubleCodes());
    }

    @Test
    public void testReadTroubleCodesNotConnectedThrows() {
        IllegalStateException e = assertThrows(IllegalStateException.class, facade::readTroubleCodes);
        assertEquals("Not connected. Choose Connect first", e.getMessage());
    }

    @Test
    public void testFacadeSharesRepositoryWithNewInstance() throws IOException {
        Path file = directory.resolve("drive.csv");
        Files.write(file, List.of("timestamp,speed", "1000,60"));
        Session imported = facade.importCsv(file).session();
        assertSame(imported, new ObdAnalyticsFacade().listSessions().get(0));
    }
}
