package ui;

import java.util.Arrays;
import java.util.List;

import model.Reading;

public class AsciiChart {

    public String render(List<Reading> readings) {
        if (readings.isEmpty()) {
            return "";
        }
        int width = Math.min(60, readings.size());
        int height = 10;
        double min = Double.MAX_VALUE;
        double max = -Double.MAX_VALUE;
        for (Reading reading : readings) {
            min = Math.min(min, reading.value());
            max = Math.max(max, reading.value());
        }
        char[][] grid = new char[height][width];
        for (char[] row : grid) {
            Arrays.fill(row, ' ');
        }
        for (int column = 0; column < width; column++) {
            double value = readings.get(column * readings.size() / width).value();
            int row = max == min ? 0 : (int) Math.round((value - min) / (max - min) * (height - 1));
            grid[height - 1 - row][column] = '*';
        }
        StringBuilder chart = new StringBuilder();
        for (int row = 0; row < height; row++) {
            double label = max == min ? max : max - (max - min) * row / (height - 1);
            chart.append(String.format("%8.1f |", label)).append(grid[row]).append(System.lineSeparator());
        }
        return chart.append("         +").append("-".repeat(width)).toString();
    }
}
