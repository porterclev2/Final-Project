package monitor;

import java.util.List;

import model.Reading;

public interface ReadingListener {
    void onReadings(List<Reading> readings);

    void onDisconnected();
}
