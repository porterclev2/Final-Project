package analysis;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

import model.SensorType;
import model.Session;

public class TripSummary {
    private final List<SummaryStatistic> statistics = List.of(new DurationStatistic(), new DistanceStatistic(),
            new AverageStatistic(SensorType.SPEED), new MaxStatistic(SensorType.SPEED), new MaxStatistic(SensorType.RPM),
            new MaxStatistic(SensorType.COOLANT_TEMP));

    public Map<String, OptionalDouble> calculate(Session session) {
        Map<String, OptionalDouble> results = new LinkedHashMap<>();
        for (SummaryStatistic statistic : statistics) {
            results.put(statistic.name(), statistic.calculate(session));
        }
        return results;
    }
}
