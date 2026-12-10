package obd;

import java.util.List;
import java.util.OptionalDouble;

import model.SensorType;

public interface VehicleDataSource {
    void initialize();

    OptionalDouble readSensor(SensorType sensor);

    List<String> readTroubleCodes();
}
