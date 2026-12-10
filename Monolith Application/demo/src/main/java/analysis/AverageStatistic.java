package analysis;

import java.util.OptionalDouble;

import model.Reading;
import model.SensorType;
import model.Session;

public class AverageStatistic implements SummaryStatistic {
    private final SensorType sensor;

    public AverageStatistic(SensorType sensor) {
        this.sensor = sensor;
    }

    @Override
    public String name() {
        return "Average " + (sensor == SensorType.RPM ? "RPM" : sensor.label());
    }

    @Override
    public OptionalDouble calculate(Session session) {
        return session.readingsFor(sensor).stream().mapToDouble(Reading::value).average();
    }
}
