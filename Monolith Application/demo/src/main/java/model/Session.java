package model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class Session {
    private final String name;
    private final Instant startTime;
    private final List<Reading> readings = new ArrayList<>();

    public Session(String name, Instant startTime) {
        this.name = name;
        this.startTime = startTime;
    }

    public String getName() {
        return name;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public List<Reading> getReadings() {
        return Collections.unmodifiableList(readings);
    }

    public void add(Reading reading) {
        readings.add(reading);
    }

    public List<Reading> readingsFor(SensorType sensor) {
        List<Reading> matching = new ArrayList<>();
        for (Reading reading : readings) {
            if (reading.sensor() == sensor) {
                matching.add(reading);
            }
        }
        return matching;
    }

    public Set<SensorType> sensors() {
        Set<SensorType> sensors = new LinkedHashSet<>();
        for (Reading reading : readings) {
            sensors.add(reading.sensor());
        }
        return sensors;
    }

    public int size() {
        return readings.size();
    }

    @Override
    public String toString() {
        return name + " (" + readings.size() + " readings)";
    }
}
