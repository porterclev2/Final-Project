package obd;

import java.util.ArrayList;
import java.util.List;

import org.simplejavable.Adapter;
import org.simplejavable.Peripheral;

public class ConnectionFactory {
    public static final String SIMULATED = "SIMULATED";

    public static List<String> scanDevices() {
        List<String> devices = new ArrayList<>();
        try {
            if (Adapter.isBluetoothEnabled() && !Adapter.getAdapters().isEmpty()) {
                Adapter adapter = Adapter.getAdapters().get(0);
                adapter.scanFor(5000);
                for (Peripheral found : adapter.scanGetResults()) {
                    String identifier = found.getIdentifier();
                    if (identifier != null && !identifier.isBlank()) {
                        devices.add(identifier);
                    }
                }
            }
        } catch (Exception | LinkageError e) {
            devices.clear();
        }
        devices.add(SIMULATED);
        return devices;
    }

    public static ObdConnection create(String device) {
        if (device.equalsIgnoreCase(SIMULATED)) {
            return new SimulatedObdConnection();
        }
        if (!Adapter.isBluetoothEnabled()) {
            throw new IllegalStateException("Bluetooth is off");
        }
        List<Adapter> adapters = Adapter.getAdapters();
        if (adapters.isEmpty()) {
            throw new IllegalStateException("No Bluetooth adapter");
        }
        Adapter adapter = adapters.get(0);
        try {
            adapter.scanFor(5000);
        } catch (Exception e) {
            throw new IllegalStateException("Scan failed: " + e.getMessage(), e);
        }
        for (Peripheral found : adapter.scanGetResults()) {
            String identifier = found.getIdentifier();
            if (identifier != null && identifier.toUpperCase().contains(device.toUpperCase())) {
                return new BleObdConnection(found);
            }
        }
        throw new IllegalStateException("No device named " + device);
    }
}
