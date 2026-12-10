package monitor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;
import java.util.concurrent.CopyOnWriteArrayList;

import model.Reading;
import model.SensorType;
import obd.VehicleDataSource;

public class LiveMonitor {
    private final VehicleDataSource source;
    private final List<ReadingListener> listeners = new CopyOnWriteArrayList<>();
    private volatile Thread thread;

    public LiveMonitor(VehicleDataSource source) {
        this.source = source;
    }

    public synchronized void start() {
        if (thread != null) {
            return;
        }
        Thread poller = new Thread(() -> {
            while (thread == Thread.currentThread()) {
                if (!poll()) {
                    thread = null;
                    return;
                }
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    return;
                }
            }
        });
        poller.setDaemon(true);
        thread = poller;
        poller.start();
    }

    public void stop() {
        Thread poller;
        synchronized (this) {
            poller = thread;
            thread = null;
        }
        if (poller == null || poller == Thread.currentThread()) {
            return;
        }
        poller.interrupt();
        try {
            poller.join(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void addListener(ReadingListener listener) {
        listeners.add(listener);
    }

    public void removeListener(ReadingListener listener) {
        listeners.remove(listener);
    }

    private boolean poll() {
        Instant now = Instant.now();
        List<Reading> readings = new ArrayList<>();
        try {
            for (SensorType sensor : SensorType.values()) {
                OptionalDouble value = source.readSensor(sensor);
                if (value.isPresent()) {
                    readings.add(new Reading(now, sensor, value.getAsDouble()));
                }
            }
        } catch (RuntimeException e) {
            for (ReadingListener listener : listeners) {
                listener.onDisconnected();
            }
            return false;
        }
        for (ReadingListener listener : listeners) {
            listener.onReadings(readings);
        }
        return true;
    }
}
