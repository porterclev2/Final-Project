package monitor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import model.Reading;
import model.SensorType;
import model.Session;
import storage.SessionRepository;

public class SessionRecorderTest {

    @TempDir
    Path directory;

    String previousDirectory;
    SessionRepository repository;
    Session session = new Session("trip", Instant.ofEpochMilli(0));
    SessionRecorder recorder;
    List<Reading> readings = List.of(new Reading(Instant.ofEpochMilli(0), SensorType.SPEED, 60),
            new Reading(Instant.ofEpochMilli(0), SensorType.RPM, 2000));

    @BeforeEach
    public void setUp() {
        previousDirectory = System.getProperty("obd.sessions.dir");
        System.setProperty("obd.sessions.dir", directory.toString());
        repository = SessionRepository.getInstance();
        recorder = new SessionRecorder(session, repository);
    }

    @AfterEach
    public void tearDown() {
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

    @Test
    public void testConstructorSavesNothing() {
        assertTrue(repository.findAll().isEmpty());
        assertEquals(0, session.size());
    }

    @Test
    public void testIsRecordingAfterConstructor() {
        assertTrue(recorder.isRecording());
    }

    @Test
    public void testIsRecordingFalseAfterStop() {
        recorder.stop();
        assertFalse(recorder.isRecording());
    }

    @Test
    public void testIsRecordingFalseAfterDisconnect() {
        captureOutput(recorder::onDisconnected);
        assertFalse(recorder.isRecording());
    }

    @Test
    public void testOnReadingsAddsToSession() {
        recorder.onReadings(readings);
        assertEquals(readings, session.getReadings());
    }

    @Test
    public void testStopSavesAndReturnsCount() {
        recorder.onReadings(readings);
        assertEquals(2, recorder.stop());
        assertEquals(1, repository.findAll().size());
        assertSame(session, repository.findAll().get(0));
        assertTrue(Files.exists(directory.resolve("trip.csv")));
    }

    @Test
    public void testOnReadingsAfterStopIsIgnored() {
        recorder.stop();
        recorder.onReadings(readings);
        assertEquals(0, session.size());
    }

    @Test
    public void testOnDisconnectedSavesPartialSession() {
        recorder.onReadings(readings);
        String output = captureOutput(recorder::onDisconnected);
        assertEquals("Disconnected, partial session saved (2 readings)", output.strip());
        assertEquals(List.of(session), repository.findAll());
        assertTrue(Files.exists(directory.resolve("trip.csv")));
    }

    @Test
    public void testOnReadingsAfterDisconnectIsIgnored() {
        captureOutput(recorder::onDisconnected);
        recorder.onReadings(readings);
        assertEquals(0, session.size());
    }

    @Test
    public void testStopTwiceSavesOnce() {
        recorder.stop();
        recorder.stop();
        assertEquals(1, repository.findAll().size());
    }

    @Test
    public void testStopAfterDisconnectReturnsCountWithoutSavingAgain() {
        recorder.onReadings(readings);
        captureOutput(recorder::onDisconnected);
        assertEquals(2, recorder.stop());
        assertEquals(1, repository.findAll().size());
    }

    @Test
    public void testOnDisconnectedTwiceSavesOnce() {
        captureOutput(() -> {
            recorder.onDisconnected();
            recorder.onDisconnected();
        });
        assertEquals(1, repository.findAll().size());
    }
}
