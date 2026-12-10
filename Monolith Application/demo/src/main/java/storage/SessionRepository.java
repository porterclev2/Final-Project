package storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import model.Session;

public class SessionRepository {
    private static SessionRepository instance;

    private final Path directory;
    private final List<Session> sessions = new ArrayList<>();

    private SessionRepository(Path directory) {
        this.directory = directory;
        if (!Files.isDirectory(directory)) {
            return;
        }
        List<Path> files;
        try (Stream<Path> listing = Files.list(directory)) {
            files = listing.filter(p -> p.toString().endsWith(".csv")).sorted().toList();
        } catch (IOException e) {
            System.out.println("Could not load sessions: " + e.getMessage());
            return;
        }
        for (Path file : files) {
            try {
                sessions.add(CsvSessionFile.read(file).session());
            } catch (IOException e) {
                continue;
            }
        }
    }

    public static synchronized SessionRepository getInstance() {
        Path directory = Path.of(System.getProperty("obd.sessions.dir", "sessions"));
        if (instance == null || !instance.directory.equals(directory)) {
            instance = new SessionRepository(directory);
        }
        return instance;
    }

    public synchronized void save(Session session) {
        sessions.add(session);
        try {
            Files.createDirectories(directory);
            CsvSessionFile.write(session, directory.resolve(session.getName() + ".csv"));
        } catch (IOException e) {
            System.out.println("Could not save session: " + e.getMessage());
        }
    }

    public synchronized List<Session> findAll() {
        return List.copyOf(sessions);
    }
}
