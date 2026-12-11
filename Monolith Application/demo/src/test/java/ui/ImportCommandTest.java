package ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

public class ImportCommandTest extends ConsoleTestSupport {

    private String execute(String path) {
        return capture(new ImportCommand(facade, input(path))::execute);
    }

    @Test
    public void testLabel() {
        assertEquals("Import CSV", new ImportCommand(facade, input()).label());
    }

    @Test
    public void testExecuteImportsFile() throws IOException {
        Path file = directory.resolve("drive.csv");
        Files.write(file, List.of("timestamp,speed,rpm", "1000,60,2000", "bad,1,2", "2000,61"));
        assertEquals("CSV file path: Imported 2 readings, skipped 2 rows", execute(file.toString()).strip());
        assertEquals("drive", facade.listSessions().get(0).getName());
    }

    @Test
    public void testExecuteMissingTimestamp() throws IOException {
        Path file = directory.resolve("bad.csv");
        Files.write(file, List.of("time,speed", "1000,60"));
        assertEquals("CSV file path: Missing column: timestamp", execute(file.toString()).strip());
        assertTrue(facade.listSessions().isEmpty());
    }

    @Test
    public void testExecuteMissingFile() {
        String path = directory.resolve("none.csv").toString();
        assertEquals("CSV file path: Could not read " + path, execute(path).strip());
    }

    @Test
    public void testExecuteInvalidPath() {
        assertEquals("CSV file path: Could not read bad\0path", execute("bad\0path").strip());
    }
}
