package storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import model.Reading;
import model.SensorType;
import model.Session;

public class CsvSessionFileTest {

    @TempDir
    Path directory;

    private Path csv(String name, String... lines) throws IOException {
        Path file = directory.resolve(name);
        Files.write(file, List.of(lines));
        return file;
    }

    @Test
    public void testReadValidFile() throws IOException {
        ImportResult result = CsvSessionFile.read(csv("drive.csv", "timestamp,speed,rpm", "1000,60,2000", "2000,65,2100"));
        Session session = result.session();
        assertEquals(0, result.skippedRows());
        assertEquals(4, session.size());
        assertEquals(new Reading(Instant.ofEpochMilli(1000), SensorType.SPEED, 60), session.getReadings().get(0));
        assertEquals(new Reading(Instant.ofEpochMilli(2000), SensorType.RPM, 2100), session.getReadings().get(3));
    }

    @Test
    public void testReadNameWithoutExtension() throws IOException {
        assertEquals("drive", CsvSessionFile.read(csv("drive.csv", "timestamp,speed", "1000,60")).session().getName());
        assertEquals("drive.txt", CsvSessionFile.read(csv("drive.txt", "timestamp,speed", "1000,60")).session().getName());
    }

    @Test
    public void testReadStartTimeIsFirstReading() throws IOException {
        Session session = CsvSessionFile.read(csv("drive.csv", "timestamp,speed", "5000,60", "6000,61")).session();
        assertEquals(Instant.ofEpochMilli(5000), session.getStartTime());
    }

    @Test
    public void testReadStartTimeIsNowWithoutReadings() throws IOException {
        Instant before = Instant.now();
        Session session = CsvSessionFile.read(csv("empty.csv", "timestamp,speed")).session();
        assertEquals(0, session.size());
        assertTrue(!session.getStartTime().isBefore(before));
    }

    @Test
    public void testReadTrimsHeaders() throws IOException {
        Session session = CsvSessionFile.read(csv("drive.csv", " timestamp , speed ", "1000, 60 ")).session();
        assertEquals(List.of(new Reading(Instant.ofEpochMilli(1000), SensorType.SPEED, 60)), session.getReadings());
    }

    @Test
    public void testReadMissingTimestampThrows() throws IOException {
        Path file = csv("bad.csv", "time,speed", "1000,60");
        InvalidFileException e = assertThrows(InvalidFileException.class, () -> CsvSessionFile.read(file));
        assertEquals("Missing column: timestamp", e.getMessage());
    }

    @Test
    public void testReadEmptyFileThrows() throws IOException {
        Path file = csv("empty.csv");
        assertThrows(InvalidFileException.class, () -> CsvSessionFile.read(file));
    }

    @Test
    public void testReadCountsBadRows() throws IOException {
        ImportResult result = CsvSessionFile.read(csv("drive.csv", "timestamp,speed", "1000,60", "abc,61", "3000,x", "4000", "5000,64"));
        assertEquals(3, result.skippedRows());
        assertEquals(2, result.session().size());
    }

    @Test
    public void testReadSkipsBlankLinesAndCells() throws IOException {
        ImportResult result = CsvSessionFile.read(csv("drive.csv", "timestamp,speed,rpm", "", "1000,,2000", "   "));
        assertEquals(0, result.skippedRows());
        assertEquals(List.of(new Reading(Instant.ofEpochMilli(1000), SensorType.RPM, 2000)), result.session().getReadings());
    }

    @Test
    public void testReadIgnoresUnknownColumns() throws IOException {
        Session session = CsvSessionFile.read(csv("drive.csv", "timestamp,gear,speed", "1000,3,60")).session();
        assertEquals(List.of(new Reading(Instant.ofEpochMilli(1000), SensorType.SPEED, 60)), session.getReadings());
    }

    @Test
    public void testReadMissingFileThrows() {
        assertThrows(IOException.class, () -> CsvSessionFile.read(directory.resolve("none.csv")));
    }

    @Test
    public void testWriteHeaderAndRows() throws IOException {
        Session session = new Session("trip", Instant.ofEpochMilli(1000));
        session.add(new Reading(Instant.ofEpochMilli(2000), SensorType.SPEED, 65));
        session.add(new Reading(Instant.ofEpochMilli(1000), SensorType.SPEED, 60));
        session.add(new Reading(Instant.ofEpochMilli(1000), SensorType.RPM, 2000));
        Path file = directory.resolve("trip.csv");
        CsvSessionFile.write(session, file);
        assertEquals(List.of("timestamp,speed,rpm,coolant,throttle,fuel", "1000,60.0,2000.0,,,", "2000,65.0,,,,"),
                Files.readAllLines(file));
    }

    @Test
    public void testWriteThenReadRoundTrip() throws IOException {
        Session session = new Session("trip", Instant.ofEpochMilli(1000));
        for (SensorType sensor : SensorType.values()) {
            session.add(new Reading(Instant.ofEpochMilli(1000), sensor, 42.5));
        }
        Path file = directory.resolve("trip.csv");
        CsvSessionFile.write(session, file);
        ImportResult result = CsvSessionFile.read(file);
        assertEquals("trip", result.session().getName());
        assertEquals(session.getStartTime(), result.session().getStartTime());
        assertEquals(session.getReadings(), result.session().getReadings());
    }
}
