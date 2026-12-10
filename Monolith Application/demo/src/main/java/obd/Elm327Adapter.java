package obd;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;

import model.SensorType;

public class Elm327Adapter implements VehicleDataSource {
    private final ObdConnection connection;

    public Elm327Adapter(ObdConnection connection) {
        this.connection = connection;
    }

    @Override
    public void initialize() {
        connection.send("ATZ");
        connection.send("ATE0");
        connection.send("ATSP0");
    }

    @Override
    public OptionalDouble readSensor(SensorType sensor) {
        String response = connection.send(sensor.pid()).replaceAll("\\s", "");
        int start = response.indexOf("41" + sensor.pid().substring(2));
        if (start < 0) {
            return OptionalDouble.empty();
        }
        double value = sensor.decode(response.substring(start + 4));
        return Double.isNaN(value) ? OptionalDouble.empty() : OptionalDouble.of(value);
    }

    @Override
    public List<String> readTroubleCodes() {
        String response = connection.send("03").replaceAll("\\s", "");
        List<String> codes = new ArrayList<>();
        int start = response.indexOf("43");
        if (start < 0) {
            return codes;
        }
        String data = response.substring(start + 2);
        if ((data.length() / 2) % 2 == 1) {
            data = data.substring(2);
        }
        for (int i = 0; i + 4 <= data.length(); i += 4) {
            String raw = data.substring(i, i + 4);
            if (raw.equals("0000")) {
                continue;
            }
            int first = Integer.parseInt(raw.substring(0, 1), 16);
            codes.add("PCBU".charAt(first >> 2) + String.valueOf(first & 3) + raw.substring(1));
        }
        return codes;
    }

}
