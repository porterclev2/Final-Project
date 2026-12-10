package obd;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.simplejavable.Adapter;
import org.simplejavable.Peripheral;

public class ConnectionFactory {
    public static final String SIMULATED = "SIMULATED";

    private static final Map<String, Peripheral> devices = new LinkedHashMap<>();

    public static List<String> scanDevices() {
        devices.clear();
        try {
            if (Adapter.isBluetoothEnabled() && !Adapter.getAdapters().isEmpty()) {
                Adapter adapter = Adapter.getAdapters().get(0);
                adapter.scanFor(5000);
                for (Peripheral found : adapter.scanGetResults()) {
                    String identifier = found.getIdentifier();
                    if (identifier != null && !identifier.isBlank()) {
                        devices.put(identifier, found);
                    }
                }
            }
        } catch (Exception | LinkageError e) {
            devices.clear();
        }
        List<String> names = new ArrayList<>(devices.keySet());
        names.add(SIMULATED);
        return names;
    }

    public static ObdConnection create(String device) {
        if (device.equalsIgnoreCase(SIMULATED)) {
            return new SimulatedObdConnection();
        }
        for (int attempt = 0; attempt < 2; attempt++) {
            for (Map.Entry<String, Peripheral> entry : devices.entrySet()) {
                if (entry.getKey().toUpperCase().contains(device.toUpperCase())) {
                    return new BleObdConnection(entry.getValue());
                }
            }
            if (attempt == 0) {
                scanDevices();
            }
        }
        throw new IllegalStateException(Adapter.isBluetoothEnabled() ? "No device named " + device : "Bluetooth is off");
    }
}
