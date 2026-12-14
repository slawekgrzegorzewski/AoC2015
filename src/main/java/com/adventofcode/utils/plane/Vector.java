package com.adventofcode.utils.plane;

public record Vector(int x, int y) {
    public Vector(Coordinate from, Coordinate to) {
        this(to.x() - from.x(), to.y() - from.y());
    }

    public Vector negate() {
        return new Vector(-x, -y);
    }

    public Vector rotateRight90Degrees(int rotations) {
        return switch (rotations) {
            case 1 -> new Vector(y, -x);
            case 2 -> new Vector(-x, -y);
            case 3 -> new Vector(-y, x);
            default -> throw new IllegalStateException("Unexpected value: " + rotations);
        };
    }
}
