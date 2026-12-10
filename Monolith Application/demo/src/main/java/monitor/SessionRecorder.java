package monitor;

import java.util.List;

import model.Reading;
import model.Session;
import storage.SessionRepository;

public class SessionRecorder implements ReadingListener {
    private final Session session;
    private final SessionRepository repository;
    private boolean stopped;

    public SessionRecorder(Session session, SessionRepository repository) {
        this.session = session;
        this.repository = repository;
    }

    @Override
    public synchronized void onReadings(List<Reading> readings) {
        if (stopped) {
            return;
        }
        for (Reading reading : readings) {
            session.add(reading);
        }
    }

    @Override
    public synchronized void onDisconnected() {
        if (stopped) {
            return;
        }
        stopped = true;
        repository.save(session);
        System.out.println("Disconnected, partial session saved (" + session.size() + " readings)");
    }

    public synchronized boolean isRecording() {
        return !stopped;
    }

    public synchronized int stop() {
        if (!stopped) {
            stopped = true;
            repository.save(session);
        }
        return session.size();
    }
}
