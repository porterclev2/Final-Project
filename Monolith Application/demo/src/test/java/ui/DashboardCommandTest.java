package ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;
import java.util.Scanner;

import org.junit.jupiter.api.Test;

import model.Reading;
import model.SensorType;
import obd.ConnectionFactory;

public class DashboardCommandTest extends ConsoleTestSupport {

    @Test
    public void testLabel() {
        assertEquals("Dashboard", new DashboardCommand(facade, input()).label());
    }

    @Test
    public void testExecuteRequiresConnection() {
        String output = capture(new DashboardCommand(facade, input(""))::execute);
        assertEquals("Not connected. Choose Connect first", output.strip());
    }

    @Test
    public void testExecuteShowsReadingsUntilEnter() {
        facade.connect(ConnectionFactory.SIMULATED);
        Scanner enterAfterDelay = new Scanner(new java.io.InputStream() {
            boolean sent;

            @Override
            public int read() {
                if (sent) {
                    return -1;
                }
                try {
                    Thread.sleep(300);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                sent = true;
                return '\n';
            }
        });
        String output = capture(new DashboardCommand(facade, enterAfterDelay)::execute);
        assertTrue(output.startsWith("Live dashboard. Press Enter to stop."), output);
        assertTrue(output.contains("Speed "), output);
    }

    @Test
    public void testOnReadingsPrintsEverySensor() {
        DashboardCommand dashboard = new DashboardCommand(facade, input());
        String output = capture(() -> dashboard.onReadings(List.of(
                new Reading(Instant.ofEpochMilli(0), SensorType.SPEED, 60.4),
                new Reading(Instant.ofEpochMilli(0), SensorType.RPM, 2100))));
        assertEquals("Speed 60 km/h  RPM 2100 rpm  Coolant -- C  Throttle -- %  Fuel -- %", output.strip());
    }

    @Test
    public void testOnDisconnected() {
        String output = capture(new DashboardCommand(facade, input())::onDisconnected);
        assertEquals("Disconnected", output.strip());
    }
}
