package ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import model.Reading;
import model.SensorType;

public class AsciiChartTest {

    AsciiChart chart = new AsciiChart();

    private List<Reading> readings(double... values) {
        List<Reading> readings = new ArrayList<>();
        for (int i = 0; i < values.length; i++) {
            readings.add(new Reading(Instant.ofEpochMilli(i * 1000L), SensorType.SPEED, values[i]));
        }
        return readings;
    }

    @Test
    public void testRenderEmpty() {
        assertEquals("", chart.render(List.of()));
    }

    @Test
    public void testRenderRisingValues() {
        String[] lines = chart.render(readings(0, 9)).split(System.lineSeparator());
        assertEquals(11, lines.length);
        assertEquals("     9.0 | *", lines[0]);
        assertEquals("     8.0 |  ", lines[1]);
        assertEquals("     0.0 |* ", lines[9]);
        assertEquals("         +--", lines[10]);
    }

    @Test
    public void testRenderConstantValues() {
        String[] lines = chart.render(readings(90, 90)).split(System.lineSeparator());
        assertEquals("    90.0 |  ", lines[0]);
        assertEquals("    90.0 |**", lines[9]);
    }

    @Test
    public void testRenderLimitsWidthTo60() {
        String[] lines = chart.render(readings(new double[100])).split(System.lineSeparator());
        assertEquals("         +" + "-".repeat(60), lines[10]);
    }
}
