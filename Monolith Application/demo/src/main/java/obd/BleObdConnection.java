package obd;

import java.nio.charset.StandardCharsets;

import org.simplejavable.BluetoothUUID;
import org.simplejavable.Peripheral;

public class BleObdConnection implements ObdConnection {
    private static final String SERVICE_UUID = "0000fff0-0000-1000-8000-00805f9b34fb";
    private static final String WRITE_UUID = "0000fff2-0000-1000-8000-00805f9b34fb";
    private static final String NOTIFY_UUID = "0000fff1-0000-1000-8000-00805f9b34fb";

    private final Peripheral peripheral;
    private final StringBuilder buffer = new StringBuilder();

    public BleObdConnection(Peripheral peripheral) {
        this.peripheral = peripheral;
        peripheral.connect();
        peripheral.notify(new BluetoothUUID(SERVICE_UUID), new BluetoothUUID(NOTIFY_UUID), this::onNotify);
    }

    @Override
    public String send(String command) {
        synchronized (buffer) {
            buffer.setLength(0);
            peripheral.writeRequest(new BluetoothUUID(SERVICE_UUID), new BluetoothUUID(WRITE_UUID),
                    (command + "\r").getBytes(StandardCharsets.US_ASCII));
            long deadline = System.currentTimeMillis() + 5000;
            while (buffer.indexOf(">") < 0) {
                long remaining = deadline - System.currentTimeMillis();
                if (remaining <= 0) {
                    throw new IllegalStateException("Adapter did not respond to " + command);
                }
                try {
                    buffer.wait(remaining);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException("Interrupted while waiting for " + command);
                }
            }
            return buffer.substring(0, buffer.indexOf(">")).trim();
        }
    }

    @Override
    public void close() {
        peripheral.unsubscribe(new BluetoothUUID(SERVICE_UUID), new BluetoothUUID(NOTIFY_UUID));
        peripheral.disconnect();
    }

    private void onNotify(byte[] data) {
        synchronized (buffer) {
            buffer.append(new String(data, StandardCharsets.US_ASCII));
            buffer.notifyAll();
        }
    }
}
