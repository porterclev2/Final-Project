package analysis;

import java.util.List;
import java.util.OptionalDouble;

import model.Reading;
import model.SensorType;
import model.Session;

public class DistanceStatistic implements SummaryStatistic {

    @Override
    public String name() {
        return "Distance";
    }

    @Override
    public OptionalDouble calculate(Session session) {
        List<Reading> speeds = session.readingsFor(SensorType.SPEED);
        if (speeds.isEmpty()) {
            return OptionalDouble.empty();
        }
        double distance = 0;
        for (int i = 1; i < speeds.size(); i++) {
            Reading previous = speeds.get(i - 1);
            long elapsed = speeds.get(i).timestamp().toEpochMilli() - previous.timestamp().toEpochMilli();
            distance += previous.value() * elapsed / 3_600_000.0;
        }
        return OptionalDouble.of(distance);
    }
}
