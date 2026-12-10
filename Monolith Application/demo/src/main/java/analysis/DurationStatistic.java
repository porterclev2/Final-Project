package analysis;

import java.util.List;
import java.util.OptionalDouble;

import model.Reading;
import model.Session;

public class DurationStatistic implements SummaryStatistic {

    @Override
    public String name() {
        return "Duration";
    }

    @Override
    public OptionalDouble calculate(Session session) {
        List<Reading> readings = session.getReadings();
        if (readings.isEmpty()) {
            return OptionalDouble.empty();
        }
        long first = Long.MAX_VALUE;
        long last = Long.MIN_VALUE;
        for (Reading reading : readings) {
            long time = reading.timestamp().toEpochMilli();
            first = Math.min(first, time);
            last = Math.max(last, time);
        }
        return OptionalDouble.of((last - first) / 1000.0);
    }
}
