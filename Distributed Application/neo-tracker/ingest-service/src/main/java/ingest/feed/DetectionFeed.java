package ingest.feed;

import java.time.LocalDate;
import java.util.List;

public interface DetectionFeed {

    String name();

    List<DetectedObject> detect(LocalDate from, LocalDate to);
}
