package monitor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import model.Reading;
import model.SensorType;
import obd.VehicleDataSource;

public class LiveMonitorTest {

    static class FakeSource implements VehicleDataSource {
        final Map<SensorType, Double> values = new HashMap<>();
        volatile boolean broken;

        @Override
        public void initialize() {
        }

        @Override
        public OptionalDouble readSensor(SensorType sensor) {
            if (broken) {
                throw new IllegalStateException("Adapter did not respond to " + sensor.pid());
            }
            Double value = values.get(sensor);
            return value == null ? OptionalDouble.empty() : OptionalDouble.of(value);
        }

        @Override
        public List<String> readTroubleCodes() {
            return List.of();
        }
    }

    static class Listener implements ReadingListener {
        final List<List<Reading>> batches = new CopyOnWriteArrayList<>();
        final CountDownLatch firstBatch = new CountDownLatch(1);
        final CountDownLatch disconnected = new CountDownLatch(1);

        @Override
        public void onReadings(List<Reading> readings) {
            batches.add(readings);
            firstBatch.countDown();
        }

        @Override
        public void onDisconnected() {
            disconnected.countDown();
        }
    }

    FakeSource source = new FakeSource();
    LiveMonitor monitor = new LiveMonitor(source);
    Listener listener = new Listener();

    @AfterEach
    public void stopMonitor() {
        monitor.stop();
    }

    @Test
    public void testStartPollsImmediately() throws Exception {
        source.values.put(SensorType.SPEED, 60.0);
        monitor.addListener(listener);
        monitor.start();
        assertTrue(listener.firstBatch.await(500, TimeUnit.MILLISECONDS));
    }

    @Test
    public void testReadingsShareOneTimestampAndSkipMissingSensors() throws Exception {
        source.values.put(SensorType.SPEED, 60.0);
        source.values.put(SensorType.RPM, 2000.0);
        monitor.addListener(listener);
        monitor.start();
        listener.firstBatch.await(500, TimeUnit.MILLISECONDS);
        List<Reading> readings = listener.batches.get(0);
        assertEquals(2, readings.size());
        assertEquals(SensorType.SPEED, readings.get(0).sensor());
        assertEquals(60.0, readings.get(0).value());
        assertEquals(SensorType.RPM, readings.get(1).sensor());
        assertEquals(readings.get(0).timestamp(), readings.get(1).timestamp());
    }

    @Test
    public void testAddListenerNotifiesEveryListener() throws Exception {
        Listener second = new Listener();
        monitor.addListener(listener);
        monitor.addListener(second);
        monitor.start();
        assertTrue(listener.firstBatch.await(500, TimeUnit.MILLISECONDS));
        assertTrue(second.firstBatch.await(500, TimeUnit.MILLISECONDS));
    }

    @Test
    public void testRemoveListener() throws Exception {
        Listener kept = new Listener();
        monitor.addListener(listener);
        monitor.addListener(kept);
        monitor.removeListener(listener);
        monitor.start();
        assertTrue(kept.firstBatch.await(500, TimeUnit.MILLISECONDS));
        assertTrue(listener.batches.isEmpty());
    }

    @Test
    public void testStopEndsPolling() throws Exception {
        monitor.addListener(listener);
        monitor.start();
        listener.firstBatch.await(500, TimeUnit.MILLISECONDS);
        monitor.stop();
        int count = listener.batches.size();
        Thread.sleep(1200);
        assertEquals(count, listener.batches.size());
    }

    @Test
    public void testStartTwicePollsOnce() throws Exception {
        monitor.addListener(listener);
        monitor.start();
        monitor.start();
        listener.firstBatch.await(500, TimeUnit.MILLISECONDS);
        Thread.sleep(200);
        assertEquals(1, listener.batches.size());
    }

    @Test
    public void testDisconnectNotifiesListenersAndStopsPolling() throws Exception {
        source.broken = true;
        monitor.addListener(listener);
        monitor.start();
        assertTrue(listener.disconnected.await(500, TimeUnit.MILLISECONDS));
        Thread.sleep(1200);
        assertTrue(listener.batches.isEmpty());
    }
}
