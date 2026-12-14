package com.adventofcode.utils.plane;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public record Coordinate(int x, int y) {
    public static final Comparator<Coordinate> READING_ORDER =
            Comparator.comparingInt(Coordinate::y).thenComparingInt(Coordinate::x);

    public static Coordinate zero() {
        return new Coordinate(0, 0);
    }

    public Coordinate move(Direction direction) {
        return move(direction, 1);
    }

    public Coordinate move(Direction direction, int steps) {
        return switch (direction) {
            case UP -> new Coordinate(x, y - steps);
            case DOWN -> new Coordinate(x, y + steps);
            case LEFT -> new Coordinate(x - steps, y);
            case RIGHT -> new Coordinate(x + steps, y);
        };
    }

    public long manhattanDistance(Coordinate other) {
        return Math.abs((long) x - other.x) + Math.abs((long) y - other.y);
    }

    public Coordinate left() {
        return new Coordinate(x - 1, y);
    }

    public Coordinate leftUp() {
        return new Coordinate(x - 1, y - 1);
    }

    public Coordinate up() {
        return new Coordinate(x, y - 1);
    }

    public Coordinate rightUp() {
        return new Coordinate(x + 1, y - 1);
    }

    public Coordinate right() {
        return new Coordinate(x + 1, y);
    }

    public Coordinate rightDown() {
        return new Coordinate(x + 1, y + 1);
    }

    public Coordinate down() {
        return new Coordinate(x, y + 1);
    }

    public Coordinate leftDown() {
        return new Coordinate(x - 1, y + 1);
    }


    public Coordinate add(Vector vector) {
        return new Coordinate(x + vector.x(), y + vector.y());
    }

    public Coordinate mirrorHorizontally(Coordinate center) {
        return new Coordinate(2 * center.x() - x, y);
    }

    public Coordinate rotateRight(Coordinate center, int rotations) {
        return center.add(new Vector(center, this).rotateRight90Degrees(rotations));
    }

    public Stream<Coordinate> surroundings() {
        return Stream.of(up(), down(), left(), right());
    }

    public List<Coordinate> surroundings8() {
        return List.of(leftUp(), up(), rightUp(), right(), rightDown(), down(), leftDown(), left());
    }

    public <T> Optional<T> getValue(T[][] map) {
        if (!isInBounds(map)) {
            return Optional.empty();
        }
        return Optional.ofNullable(map[y][x]);
    }

    public Optional<Character> getValue(char[][] map) {
        if (!isInBounds(map)) {
            return Optional.empty();
        }
        return Optional.of(map[y][x]);
    }

    public <T> void setValue(T[][] map, T value) {
        if (!isInBounds(map)) {
            throw new IllegalStateException("Not in bound of the map");
        }
        map[y][x] = value;
    }

    public void setValue(char[][] map, char value) {
        if (!isInBounds(map)) {
            throw new IllegalStateException("Not in bound of the map");
        }
        map[y][x] = value;
    }

    public <T> boolean isInBounds(T[][] map) {
        return y >= 0 && y < map.length && x >= 0 && x < map[y].length;
    }

    public boolean isInBounds(char[][] map) {
        return y >= 0 && y < map.length && x >= 0 && x < map[y].length;
    }
}

