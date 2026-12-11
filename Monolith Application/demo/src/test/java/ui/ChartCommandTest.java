package ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;

import org.junit.jupiter.api.Test;

public class ChartCommandTest extends ConsoleTestSupport {

    private String execute(String... lines) {
        return capture(new ChartCommand(facade, input(lines))::execute);
    }

    @Test
    public void testLabel() {
        assertEquals("Chart", new ChartCommand(facade, input()).label());
    }

    @Test
    public void testExecuteWithNoSessions() {
        assertEquals("No sessions", execute().strip());
    }

    @Test
    public void testExecuteInvalidSession() throws IOException {
        importCsv("trip.csv", "timestamp,speed", "0,30");
        assertTrue(execute("2").contains("Invalid session"));
        assertTrue(execute("x").contains("Invalid session"));
    }

    @Test
    public void testExecuteSessionWithoutData() throws IOException {
        importCsv("empty.csv", "timestamp,speed");
        assertTrue(execute("1").endsWith("Session: No data" + System.lineSeparator()));
    }

    @Test
    public void testExecuteInvalidSensor() throws IOException {
        importCsv("trip.csv", "timestamp,speed", "0,30");
        assertTrue(execute("1", "5").contains("Invalid sensor"));
    }

    @Test
    public void testExecuteDrawsChart() throws IOException {
        importCsv("trip.csv", "timestamp,speed,rpm", "0,30,1000", "1000,60,2000");
        String output = execute("1", "2");
        assertTrue(output.contains("1. trip (4 readings)"), output);
        assertTrue(output.contains("1. speed" + System.lineSeparator() + "2. rpm"), output);
        assertTrue(output.contains("rpm over time (2 readings)"), output);
        assertTrue(output.contains("  2000.0 | *"), output);
        assertTrue(output.contains("  1000.0 |* "), output);
    }
}
