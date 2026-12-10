package monitor;

import java.util.List;
import java.util.function.Consumer;

import model.Reading;
import model.Session;

public class SessionRecorder implements ReadingListener {
    private final Session session;
    private final Consumer<Session> saver;
    private boolean stopped;

    public SessionRecorder(Session session, Consumer<Session> saver) {
        this.session = session;
        this.saver = saver;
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
        saver.accept(session);
        System.out.println("Disconnected, partial session saved (" + session.size() + " readings)");
    }

    public synchronized int stop() {
        if (!stopped) {
            stopped = true;
            saver.accept(session);
        }
        return session.size();
    }
}
