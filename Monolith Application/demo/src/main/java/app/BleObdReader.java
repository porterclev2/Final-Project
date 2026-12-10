package app;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.simplejavable.Adapter;
import org.simplejavable.BluetoothUUID;
import org.simplejavable.Peripheral;

public class BleObdReader {
    private Peripheral peripheral;
    private boolean simulated;

    public void connect(String deviceName) {
        if (deviceName.equalsIgnoreCase("SIMULATED")) {
            simulated = true;
            return;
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
            if (identifier != null && identifier.toUpperCase().contains(deviceName.toUpperCase())) {
                found.connect();
                peripheral = found;
                for (String command : new String[] {"ATZ", "ATE0", "ATSP0"}) {
                    StringBuilder response = new StringBuilder();
                    peripheral.notify(new BluetoothUUID("0000fff0-0000-1000-8000-00805f9b34fb"),
                            new BluetoothUUID("0000fff1-0000-1000-8000-00805f9b34fb"), data -> {
                                synchronized (response) {
                                    response.append(new String(data, StandardCharsets.US_ASCII));
                                    response.notifyAll();
                                }
                            });
                    peripheral.writeRequest(new BluetoothUUID("0000fff0-0000-1000-8000-00805f9b34fb"),
                            new BluetoothUUID("0000fff2-0000-1000-8000-00805f9b34fb"),
                            (command + "\r").getBytes(StandardCharsets.US_ASCII));
                    synchronized (response) {
                        long deadline = System.currentTimeMillis() + 5000;
                        while (response.indexOf(">") < 0) {
                            long remaining = deadline - System.currentTimeMillis();
                            if (remaining <= 0) {
                                throw new IllegalStateException("Adapter did not respond to " + command);
                            }
                            try {
                                response.wait(remaining);
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                                throw new IllegalStateException("Interrupted while waiting for " + command);
                            }
                        }
                    }
                    peripheral.unsubscribe(new BluetoothUUID("0000fff0-0000-1000-8000-00805f9b34fb"),
                            new BluetoothUUID("0000fff1-0000-1000-8000-00805f9b34fb"));
                }
                return;
            }
        }
        throw new IllegalStateException("No device named " + deviceName);
    }

    public double read(String sensor) {
        String pid;
        switch (sensor) {
            case "speed":
                pid = "010D";
                break;
            case "rpm":
                pid = "010C";
                break;
            case "coolant":
                pid = "0105";
                break;
            case "throttle":
                pid = "0111";
                break;
            case "fuel":
                pid = "012F";
                break;
            default:
                throw new IllegalArgumentException("Unknown sensor: " + sensor);
        }
        if (simulated) {
            double t = System.currentTimeMillis() / 1000.0;
            switch (sensor) {
                case "speed":
                    return Math.round(60 + 20 * Math.sin(t / 10));
                case "rpm":
                    return Math.round(2000 + 600 * Math.sin(t / 10));
                case "coolant":
                    return 90;
                case "throttle":
                    return Math.round(20 + 10 * Math.sin(t / 5));
                default:
                    return 62;
            }
        }
        if (peripheral == null) {
            throw new IllegalStateException("Not connected");
        }
        StringBuilder reply = new StringBuilder();
        peripheral.notify(new BluetoothUUID("0000fff0-0000-1000-8000-00805f9b34fb"),
                new BluetoothUUID("0000fff1-0000-1000-8000-00805f9b34fb"), data -> {
                    synchronized (reply) {
                        reply.append(new String(data, StandardCharsets.US_ASCII));
                        reply.notifyAll();
                    }
                });
        peripheral.writeRequest(new BluetoothUUID("0000fff0-0000-1000-8000-00805f9b34fb"),
                new BluetoothUUID("0000fff2-0000-1000-8000-00805f9b34fb"),
                (pid + "\r").getBytes(StandardCharsets.US_ASCII));
        synchronized (reply) {
            long deadline = System.currentTimeMillis() + 5000;
            while (reply.indexOf(">") < 0) {
                long remaining = deadline - System.currentTimeMillis();
                if (remaining <= 0) {
                    throw new IllegalStateException("Adapter did not respond to " + pid);
                }
                try {
                    reply.wait(remaining);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException("Interrupted while waiting for " + pid);
                }
            }
        }
        peripheral.unsubscribe(new BluetoothUUID("0000fff0-0000-1000-8000-00805f9b34fb"),
                new BluetoothUUID("0000fff1-0000-1000-8000-00805f9b34fb"));
        String response = reply.substring(0, reply.indexOf(">")).replaceAll("\\s", "");
        int start = response.indexOf("41" + pid.substring(2));
        if (start < 0) {
            return Double.NaN;
        }
        String data = response.substring(start + 4);
        if (data.length() < (sensor.equals("rpm") ? 4 : 2)) {
            return Double.NaN;
        }
        int a = Integer.parseInt(data.substring(0, 2), 16);
        switch (sensor) {
            case "speed":
                return a;
            case "rpm":
                return (a * 256 + Integer.parseInt(data.substring(2, 4), 16)) / 4.0;
            case "coolant":
                return a - 40;
            default:
                return a * 100.0 / 255;
        }
    }

    public List<String> readCodes() {
        if (simulated) {
            return List.of("P0301", "P0420");
        }
        if (peripheral == null) {
            throw new IllegalStateException("Not connected");
        }
        StringBuilder reply = new StringBuilder();
        peripheral.notify(new BluetoothUUID("0000fff0-0000-1000-8000-00805f9b34fb"),
                new BluetoothUUID("0000fff1-0000-1000-8000-00805f9b34fb"), data -> {
                    synchronized (reply) {
                        reply.append(new String(data, StandardCharsets.US_ASCII));
                        reply.notifyAll();
                    }
                });
        peripheral.writeRequest(new BluetoothUUID("0000fff0-0000-1000-8000-00805f9b34fb"),
                new BluetoothUUID("0000fff2-0000-1000-8000-00805f9b34fb"),
                "03\r".getBytes(StandardCharsets.US_ASCII));
        synchronized (reply) {
            long deadline = System.currentTimeMillis() + 5000;
            while (reply.indexOf(">") < 0) {
                long remaining = deadline - System.currentTimeMillis();
                if (remaining <= 0) {
                    throw new IllegalStateException("Adapter did not respond to 03");
                }
                try {
                    reply.wait(remaining);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException("Interrupted while waiting for 03");
                }
            }
        }
        peripheral.unsubscribe(new BluetoothUUID("0000fff0-0000-1000-8000-00805f9b34fb"),
                new BluetoothUUID("0000fff1-0000-1000-8000-00805f9b34fb"));
        String response = reply.substring(0, reply.indexOf(">")).replaceAll("\\s", "");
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
