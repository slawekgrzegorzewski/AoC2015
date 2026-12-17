package com.adventofcode.utils.plane;

public record Coordinate3D(int x, int y, int z) {
    public static Coordinate3D zero() {
        return new Coordinate3D(0, 0, 0);
    }

    public long manhattanDistance(Coordinate3D other) {
        return Math.abs((long) x - other.x)
                + Math.abs((long) y - other.y)
                + Math.abs((long) z - other.z);
    }

    public Coordinate3D moveX(long steps) {
        return new Coordinate3D(Math.toIntExact(x + steps), y, z);
    }

    public Coordinate3D moveY(long steps) {
        return new Coordinate3D(x, Math.toIntExact(y + steps), z);
    }

    public Coordinate3D moveZ(long steps) {
        return new Coordinate3D(x, y, Math.toIntExact(z + steps));
    }
}
