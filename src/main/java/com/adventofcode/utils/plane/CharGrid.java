package com.adventofcode.utils.plane;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public final class CharGrid {
    private final char[][] grid;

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

    private void print(char[][] lights) {
        for (char[] row : lights) {
            System.out.println(new String(row));
        }
        System.out.println();
    }
}
