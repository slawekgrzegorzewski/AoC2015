package com.adventofcode.utils.plane;

public final class DirectionMask {
    private static final int RIGHT_BIT = 1;
    private static final int LEFT_BIT = 2;
    private static final int DOWN_BIT = 4;
    private static final int UP_BIT = 8;
    private static final DirectionMask EMPTY = new DirectionMask(0);

    private final int bits;

    private DirectionMask(int bits) {
        this.bits = bits;
    }

    public static DirectionMask empty() {
        return EMPTY;
    }

    public static DirectionMask sumOf(Direction... directions) {
        int bits = 0;
        for (Direction direction : directions) {
            bits |= bit(direction);
        }
        return new DirectionMask(bits);
    }

    public boolean contains(Direction direction) {
        return (bits & bit(direction)) != 0;
    }

    public boolean contains(DirectionMask required) {
        return (bits & required.bits) == required.bits;
    }

    public DirectionMask with(Direction direction) {
        return new DirectionMask(bits | bit(direction));
    }

    public Direction first() {
        return fromBit(Integer.lowestOneBit(bits));
    }

    public Direction secondDirectionOtherThan(Direction direction) {
        return fromBit(bits & ~bit(direction));
    }

    private static int bit(Direction direction) {
        return switch (direction) {
            case RIGHT -> RIGHT_BIT;
            case LEFT -> LEFT_BIT;
            case DOWN -> DOWN_BIT;
            case UP -> UP_BIT;
        };
    }

    private static Direction fromBit(int bit) {
        return switch (bit) {
            case RIGHT_BIT -> Direction.RIGHT;
            case LEFT_BIT -> Direction.LEFT;
            case DOWN_BIT -> Direction.DOWN;
            case UP_BIT -> Direction.UP;
            default -> throw new IllegalArgumentException("Expected a single direction bit: " + bit);
        };
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof DirectionMask mask && bits == mask.bits;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(bits);
    }
}
