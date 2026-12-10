package app;

import java.util.ArrayList;
import java.util.List;

import model.SensorType;
import obd.ObdConnection;

public class BleObdReader {
    private final ObdConnection connection;

    public BleObdReader(ObdConnection connection) {
        this.connection = connection;
        connection.send("ATZ");
        connection.send("ATE0");
        connection.send("ATSP0");
    }

    public double read(SensorType sensor) {
        String response = connection.send(sensor.pid()).replaceAll("\\s", "");
        int start = response.indexOf("41" + sensor.pid().substring(2));
        if (start < 0) {
            return Double.NaN;
        }
        return sensor.decode(response.substring(start + 4));
    }

    public List<String> readCodes() {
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

    public String describeCode(String code) {
        switch (code) {
            case "P0128":
                return "Coolant temperature below thermostat regulating temperature";
            case "P0171":
                return "System too lean (bank 1)";
            case "P0300":
                return "Random or multiple cylinder misfire detected";
            case "P0301":
                return "Cylinder 1 misfire detected";
            case "P0302":
                return "Cylinder 2 misfire detected";
            case "P0303":
                return "Cylinder 3 misfire detected";
            case "P0304":
                return "Cylinder 4 misfire detected";
            case "P0420":
                return "Catalyst system efficiency below threshold (bank 1)";
            case "P0442":
                return "Evaporative emission system small leak detected";
            case "P0455":
                return "Evaporative emission system large leak detected";
            default:
                return "Unknown code";
        }
    }
}
