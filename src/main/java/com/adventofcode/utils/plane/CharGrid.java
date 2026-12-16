package com.adventofcode.utils.plane;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

public final class CharGrid {
    private final char[][] grid;

    public static CharGrid of(List<String> lines) {
        return new CharGrid(lines.stream().map(String::toCharArray).toArray(char[][]::new));
    }

    public int getHeight() {
        return grid.length;
    }

    public int getWidth() {
        return getHeight() > 0 ? grid[0].length : 0;
    }

    public CharGrid(char[][] grid) {
        this.grid = grid;
    }

    public static char[][] parseLines(List<String> lines) {
        return lines.stream().map(String::toCharArray).toArray(char[][]::new);
    }

    public static char[][] copyOf(char[][] grid) {
        return Arrays.stream(grid).map(char[]::clone).toArray(char[][]::new);
    }

    public CharGrid copy() {
        return new CharGrid(Arrays.stream(grid).map(char[]::clone).toArray(char[][]::new));
    }

    public Optional<Character> getValue(Coordinate c) {
        return c.getValue(grid);
    }

    public void setValue(Coordinate coordinate, char value) {
        coordinate.setValue(grid, value);
    }

    public Optional<Coordinate> find(char value) {
        for (int y = 0; y < grid.length; y++) {
            char[] row = grid[y];
            for (int x = 0; x < row.length; x++) {
                if (row[x] == value) {
                    return Optional.of(new Coordinate(x, y));
                }
            }
        }
        return Optional.empty();
    }

    public List<Coordinate> findAll(char value) {
        List<Coordinate> matches = new ArrayList<>();
        for (int y = 0; y < grid.length; y++) {
            char[] row = grid[y];
            for (int x = 0; x < row.length; x++) {
                if (row[x] == value) {
                    matches.add(new Coordinate(x, y));
                }
            }
        }
        return matches;
    }

    public List<Coordinate> findAll(Pattern pattern) {
        List<Coordinate> matches = new ArrayList<>();
        for (int y = 0; y < grid.length; y++) {
            char[] row = grid[y];
            for (int x = 0; x < row.length; x++) {
                if (pattern.matcher(String.valueOf(row[x])).matches()) {
                    matches.add(new Coordinate(x, y));
                }
            }
        }
        return matches;
    }

    public void print() {
        for (char[] row : grid) {
            System.out.println(new String(row));
        }
        System.out.println();
    }

    public void saveToFile(Path path) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            for (char[] row : grid) {
                writer.write(row);
                writer.newLine();
            }
            writer.newLine();
        }
    }
}
