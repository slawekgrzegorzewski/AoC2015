package com.adventofcode.utils.plane;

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

    private void print(char[][] lights) {
        for (char[] row : lights) {
            System.out.println(new String(row));
        }
        System.out.println();
    }
}
