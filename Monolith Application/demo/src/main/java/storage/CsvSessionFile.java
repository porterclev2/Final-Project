package storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import model.Reading;
import model.SensorType;
import model.Session;

public class CsvSessionFile {

    public static ImportResult read(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file);
        String[] header = lines.isEmpty() ? new String[0] : lines.get(0).split(",");
        int timeColumn = -1;
        for (int i = 0; i < header.length; i++) {
            header[i] = header[i].trim();
            if (header[i].equals("timestamp")) {
                timeColumn = i;
            }
        }
        if (timeColumn < 0) {
            throw new InvalidFileException("Missing column: timestamp");
        }
        List<Reading> readings = new ArrayList<>();
        int skipped = 0;
        for (String line : lines.subList(1, lines.size())) {
            if (line.isBlank()) {
                continue;
            }
            String[] cells = line.split(",", -1);
            if (cells.length != header.length) {
                skipped++;
                continue;
            }
            List<Reading> row = new ArrayList<>();
            try {
                Instant time = Instant.ofEpochMilli(Long.parseLong(cells[timeColumn].trim()));
                for (int i = 0; i < header.length; i++) {
                    if (i == timeColumn || cells[i].isBlank()) {
                        continue;
                    }
                    for (SensorType sensor : SensorType.values()) {
                        if (sensor.label().equals(header[i])) {
                            row.add(new Reading(time, sensor, Double.parseDouble(cells[i].trim())));
                        }
                    }
                }
            } catch (NumberFormatException e) {
                skipped++;
                continue;
            }
            readings.addAll(row);
        }
        String fileName = file.getFileName().toString();
        Session session = new Session(fileName.endsWith(".csv") ? fileName.substring(0, fileName.length() - 4) : fileName,
                readings.isEmpty() ? Instant.now() : readings.get(0).timestamp());
        for (Reading reading : readings) {
            session.add(reading);
        }
        return new ImportResult(session, skipped);
    }

    public static void write(Session session, Path file) throws IOException {
        Map<Long, Map<SensorType, Double>> rows = new TreeMap<>();
        for (Reading reading : session.getReadings()) {
            rows.computeIfAbsent(reading.timestamp().toEpochMilli(), t -> new HashMap<>())
                    .put(reading.sensor(), reading.value());
        }
        StringBuilder header = new StringBuilder("timestamp");
        for (SensorType sensor : SensorType.values()) {
            header.append(',').append(sensor.label());
        }
        List<String> lines = new ArrayList<>();
        lines.add(header.toString());
        for (Map.Entry<Long, Map<SensorType, Double>> row : rows.entrySet()) {
            StringBuilder line = new StringBuilder(String.valueOf(row.getKey()));
            for (SensorType sensor : SensorType.values()) {
                Double value = row.getValue().get(sensor);
                line.append(',').append(value == null ? "" : String.valueOf(value));
            }
            lines.add(line.toString());
        }
        Files.write(file, lines);
    }
}
