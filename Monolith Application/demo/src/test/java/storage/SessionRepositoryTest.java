package storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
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

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import model.Reading;
import model.SensorType;
import model.Session;

public class SessionRepositoryTest {

    @TempDir
    Path directory;

    String previousDirectory;

    @BeforeEach
    public void setUp() {
        previousDirectory = System.getProperty("obd.sessions.dir");
        System.setProperty("obd.sessions.dir", directory.toString());
    }

    @AfterEach
    public void tearDown() {
        if (previousDirectory == null) {
            System.clearProperty("obd.sessions.dir");
        } else {
            System.setProperty("obd.sessions.dir", previousDirectory);
        }
    }

    private Session session(String name) {
        Session session = new Session(name, Instant.ofEpochMilli(1000));
        session.add(new Reading(Instant.ofEpochMilli(1000), SensorType.SPEED, 60));
        return session;
    }

    @Test
    public void testGetInstanceReturnsSameInstance() {
        assertSame(SessionRepository.getInstance(), SessionRepository.getInstance());
    }

    @Test
    public void testGetInstanceChangesWithDirectory() throws IOException {
        SessionRepository first = SessionRepository.getInstance();
        System.setProperty("obd.sessions.dir", Files.createDirectory(directory.resolve("other")).toString());
        assertNotSame(first, SessionRepository.getInstance());
    }

    @Test
    public void testGetInstanceLoadsExistingSessions() throws IOException {
        Files.write(directory.resolve("b.csv"), List.of("timestamp,speed", "2000,65"));
        Files.write(directory.resolve("a.csv"), List.of("timestamp,speed", "1000,60"));
        Files.write(directory.resolve("bad.csv"), List.of("time,speed", "1000,60"));
        Files.write(directory.resolve("notes.txt"), List.of("timestamp,speed", "1000,60"));
        List<Session> sessions = SessionRepository.getInstance().findAll();
        assertEquals(2, sessions.size());
        assertEquals("a", sessions.get(0).getName());
        assertEquals("b", sessions.get(1).getName());
    }

    @Test
    public void testGetInstanceWithMissingDirectoryIsEmpty() {
        System.setProperty("obd.sessions.dir", directory.resolve("missing").toString());
        assertTrue(SessionRepository.getInstance().findAll().isEmpty());
    }

    @Test
    public void testSaveAddsAndWritesFile() throws IOException {
        System.setProperty("obd.sessions.dir", directory.resolve("new").toString());
        SessionRepository repository = SessionRepository.getInstance();
        Session session = session("trip");
        repository.save(session);
        assertEquals(List.of(session), repository.findAll());
        assertEquals(List.of("timestamp,speed,rpm,coolant,throttle,fuel", "1000,60.0,,,,"),
                Files.readAllLines(directory.resolve("new").resolve("trip.csv")));
    }

    @Test
    public void testSaveFailurePrintsMessage() throws IOException {
        Path blocked = Files.createFile(directory.resolve("blocked"));
        System.setProperty("obd.sessions.dir", blocked.toString());
        SessionRepository repository = SessionRepository.getInstance();
        PrintStream original = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out, true));
        try {
            repository.save(session("trip"));
        } finally {
            System.setOut(original);
        }
        assertTrue(out.toString().startsWith("Could not save session: "));
        assertEquals(1, repository.findAll().size());
    }

    @Test
    public void testSavedSessionsReloadInNewInstance() throws IOException {
        SessionRepository.getInstance().save(session("trip"));
        System.setProperty("obd.sessions.dir", Files.createDirectory(directory.resolve("other")).toString());
        SessionRepository.getInstance();
        System.setProperty("obd.sessions.dir", directory.toString());
        List<Session> sessions = SessionRepository.getInstance().findAll();
        assertEquals(1, sessions.size());
        assertEquals("trip", sessions.get(0).getName());
        assertEquals(1, sessions.get(0).size());
    }

    @Test
    public void testFindAllIsUnmodifiableCopy() {
        SessionRepository repository = SessionRepository.getInstance();
        List<Session> before = repository.findAll();
        repository.save(session("trip"));
        assertTrue(before.isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> repository.findAll().add(session("other")));
    }
}
