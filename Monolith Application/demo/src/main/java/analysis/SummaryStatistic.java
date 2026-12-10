package analysis;

import java.util.OptionalDouble;

import model.Session;

public interface SummaryStatistic {
    String name();

    OptionalDouble calculate(Session session);
}
