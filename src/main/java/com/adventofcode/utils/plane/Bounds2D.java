package com.adventofcode.utils.plane;

/** Inclusive bounds of a non-empty rectangle on the integer grid. */
public record Bounds2D(int minX, int minY, int maxX, int maxY) {
    public Bounds2D {
        if (minX > maxX || minY > maxY) {
            throw new IllegalArgumentException("Invalid rectangle bounds");
        }
    }

    public static Bounds2D enclosing(Iterable<Coordinate> points) {
        var iterator = points.iterator();
        if (!iterator.hasNext()) {
            throw new IllegalArgumentException("Cannot enclose an empty set of points");
        }
        Coordinate first = iterator.next();
        int minX = first.x(), maxX = first.x();
        int minY = first.y(), maxY = first.y();
        while (iterator.hasNext()) {
            Coordinate point = iterator.next();
            minX = Math.min(minX, point.x());
            minY = Math.min(minY, point.y());
            maxX = Math.max(maxX, point.x());
            maxY = Math.max(maxY, point.y());
        }
        return new Bounds2D(minX, minY, maxX, maxY);
    }

    public long width() {
        return (long) maxX - minX + 1;
    }

    public long height() {
        return (long) maxY - minY + 1;
    }

    public Bounds2D expand(long margin) {
        if (margin < 0) {
            throw new IllegalArgumentException("Margin must be non-negative");
        }
        return new Bounds2D(
                Math.toIntExact(minX - margin),
                Math.toIntExact(minY - margin),
                Math.toIntExact(maxX + margin),
                Math.toIntExact(maxY + margin));
    }
}
