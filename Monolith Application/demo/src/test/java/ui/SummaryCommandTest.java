package ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;

import org.junit.jupiter.api.Test;

public class SummaryCommandTest extends ConsoleTestSupport {

    private String execute(String... lines) {
        return capture(new SummaryCommand(facade, input(lines))::execute);
    }

    private String row(String label, String value) {
        return String.format("%-15s %s", label, value);
    }

    @Test
    public void testLabel() {
        assertEquals("Summary", new SummaryCommand(facade, input()).label());
    }

    @Test
    public void testExecuteWithNoSessions() {
        assertEquals("No sessions", execute().strip());
    }

    @Test
    public void testExecuteInvalidSession() throws IOException {
        importCsv("trip.csv", "timestamp,speed", "0,30");
        assertTrue(execute("0").contains("Invalid session"));
    }

    @Test
    public void testExecutePrintsTable() throws IOException {
        importCsv("trip.csv", "timestamp,speed,rpm,coolant", "0,36,1000,80", "1000,36,3000,90", "2000,36,2000,85",
                "3000,72,1500,88");
        String output = execute("1");
        assertTrue(output.contains("Summary of trip"), output);
        for (String expected : new String[] {row("Duration", "3 s"), row("Distance", "0.03 km"),
                row("Average speed", "45.0 km/h"), row("Max speed", "72.0 km/h"), row("Max RPM", "3000 rpm"),
                row("Max coolant", "90 C")}) {
            assertTrue(output.contains(expected), expected);
        }
    }

    @Test
    public void testExecuteShowsNotAvailable() throws IOException {
        importCsv("trip.csv", "timestamp,speed", "0,36");
        String output = execute("1");
        assertTrue(output.contains(row("Max RPM", "N/A")), output);
        assertTrue(output.contains(row("Max coolant", "N/A")), output);
    }
}
