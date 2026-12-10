package monitor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import model.Reading;
import model.SensorType;
import model.Session;

public class SessionRecorderTest {

    Session session = new Session("trip", Instant.ofEpochMilli(0));
    List<Session> saved = new ArrayList<>();
    SessionRecorder recorder = new SessionRecorder(session, saved::add);
    List<Reading> readings = List.of(new Reading(Instant.ofEpochMilli(0), SensorType.SPEED, 60),
            new Reading(Instant.ofEpochMilli(0), SensorType.RPM, 2000));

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
        assertTrue(saved.isEmpty());
        assertEquals(0, session.size());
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
        assertEquals(1, saved.size());
        assertSame(session, saved.get(0));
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
        assertEquals(List.of(session), saved);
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
        assertEquals(1, saved.size());
    }

    @Test
    public void testStopAfterDisconnectReturnsCountWithoutSavingAgain() {
        recorder.onReadings(readings);
        captureOutput(recorder::onDisconnected);
        assertEquals(2, recorder.stop());
        assertEquals(1, saved.size());
    }

    @Test
    public void testOnDisconnectedTwiceSavesOnce() {
        captureOutput(() -> {
            recorder.onDisconnected();
            recorder.onDisconnected();
        });
        assertEquals(1, saved.size());
    }
}
