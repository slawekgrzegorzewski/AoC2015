package com.adventofcode.y2018;

import com.adventofcode.utils.plane.Coordinate;
import com.adventofcode.utils.plane.Direction;
import com.adventofcode.y2018.input.Input;
import org.jspecify.annotations.NonNull;

import java.io.IOException;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Day13 {
    private final TrackAndCarts trackAndCarts;


    public Day13() throws IOException {
        this.trackAndCarts = Input.day13();
    }

    String part1() {
        return trackCollisions(true);
    }

    String part2() {
        return trackCollisions(false);
    }

    private @NonNull String trackCollisions(boolean trackPositionOfFirstCollision) {
        Map<Coordinate, Cart> cartsByPosition = trackAndCarts.carts()
                .stream()
                .collect(
                        Collectors.toMap(
                                Cart::position,
                                Function.identity(),
                                (_, _) -> {
                                    throw new IllegalStateException("Collision");
                                },
                                HashMap::new));
        while (cartsByPosition.size() > 1) {
            List<Cart> cartsInMoveOrder = new LinkedList<>(cartsByPosition.values());
            cartsInMoveOrder.sort(Comparator.comparing(Cart::position, Coordinate.READING_ORDER));
            while (!cartsInMoveOrder.isEmpty()) {
                Cart cart = cartsInMoveOrder.removeFirst();
                cartsByPosition.remove(cart.position());
                Coordinate newCartPosition = cart.position().move(cart.direction());
                if (cartsByPosition.containsKey(newCartPosition)) {
                    if (trackPositionOfFirstCollision)
                        return formatPosition(newCartPosition);
                    cartsByPosition.remove(newCartPosition);
                    cartsInMoveOrder.removeIf(c -> c.position().equals(newCartPosition));
                } else {
                    Character trackElement = trackAndCarts.track().get(newCartPosition);
                    cartsByPosition.put(
                            newCartPosition,
                            new Cart(
                                    cart.id(),
                                    newCartPosition,
                                    nextDirection(cart.direction(), trackElement, cart.turns()),
                                    cart.turns() + (trackElement == '+' ? 1 : 0)));
                }
            }
        }
        return formatPosition(cartsByPosition.values().iterator().next().position());
    }

    public record TrackAndCarts(Map<Coordinate, Character> track, List<Cart> carts) {
    }

    public record Cart(int id, Coordinate position, Direction direction, int turns) {
    }

    private static String formatPosition(Coordinate position) {
        return position.x() + "," + position.y();
    }

    private static Direction nextDirection(Direction direction, char trackElement, int turnsCount) {
        boolean horizontal = direction == Direction.LEFT || direction == Direction.RIGHT;
        return switch (trackElement) {
            case '/' -> horizontal ? direction.turnLeft() : direction.turnRight();
            case '\\' -> horizontal ? direction.turnRight() : direction.turnLeft();
            case '|', '-' -> direction;
            case '+' -> switch ((turnsCount + 1) % 3) {
                case 0 -> direction.turnLeft();
                case 1 -> direction;
                case 2 -> direction.turnRight();
                default -> throw new IllegalStateException("Unexpected turn count: " + turnsCount);
            };
            default -> throw new IllegalStateException("Unexpected value: " + trackElement);
        };
    }
}
