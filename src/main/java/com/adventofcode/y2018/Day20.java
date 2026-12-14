package com.adventofcode.y2018;

import com.adventofcode.utils.GraphSearch;
import com.adventofcode.utils.plane.Coordinate;
import com.adventofcode.y2018.input.Input;

import java.io.IOException;
import java.util.*;

public class Day20 {
    public static final Coordinate START_LOCATION = Coordinate.zero();
    private final String regex;

    public Day20() throws IOException {
        this(Input.day20());
    }

    public Day20(String regex) {
        this.regex = regex;
    }

    long part1() {
        return discoverFacility()
                .roomsByCoordinate()
                .values()
                .stream()
                .mapToInt(r -> r.distance)
                .max()
                .orElseThrow();
    }

    long part2() {
        return discoverFacility()
                .roomsByCoordinate()
                .values()
                .stream()
                .mapToInt(r -> r.distance)
                .filter(i -> i >= 1000)
                .count();
    }

    private MapDiscovery discoverFacility() {
        MapDiscovery mapDiscovery = new MapDiscovery(new HashMap<>(), START_LOCATION);
        mapDiscovery.roomsByCoordinate().put(START_LOCATION, new Room(START_LOCATION, new HashSet<>()));
        followRegex(
                regex.replace("^", "").replace("$", ""),
                mapDiscovery,
                START_LOCATION);
        GraphSearch.bfs(mapDiscovery.roomsByCoordinate().get(START_LOCATION), Room::nextRooms)
                .forEach((room, distance) -> room.distance = distance);
        return mapDiscovery;
    }

    private static Coordinate followRegex(String regex, MapDiscovery mapDiscovery, Coordinate startPoint) {
        List<String> branches = branches(regex);
        Coordinate currentPoint = null;
        for (String branch : branches) {
            currentPoint = startPoint;
            List<String> segments = segments(branch);
            for (String segment : segments) {
                if (segment.contains("|") || segment.contains("(")) {
                    currentPoint = followRegex(segment, mapDiscovery, currentPoint);
                } else {
                    currentPoint = follow(segment, mapDiscovery, currentPoint);
                }
            }
        }
        return currentPoint;
    }

    private static Coordinate follow(String path, MapDiscovery mapDiscovery, Coordinate startPoint) {
        char[] pathChars = path.toCharArray();
        Coordinate currentPoint = startPoint;
        Room currentRoom = mapDiscovery.roomsByCoordinate().get(currentPoint);
        for (char pathChar : pathChars) {
            currentPoint = switch (pathChar) {
                case 'N' -> currentPoint.up();
                case 'S' -> currentPoint.down();
                case 'W' -> currentPoint.left();
                case 'E' -> currentPoint.right();
                default -> throw new IllegalArgumentException("Invalid direction: " + pathChar);
            };
            Room nextRoom = mapDiscovery.roomsByCoordinate().computeIfAbsent(
                    currentPoint,
                    k -> new Room(k, new HashSet<>()));
            currentRoom.nextRooms().add(nextRoom);
            nextRoom.nextRooms().add(currentRoom);
            currentRoom = nextRoom;
        }
        return currentPoint;
    }

    public record MapDiscovery(Map<Coordinate, Room> roomsByCoordinate, Coordinate startLocation) {
    }

    public static final class Room {
        private final Coordinate coordinate;
        private final Set<Room> nextRooms;
        private int distance = Integer.MAX_VALUE;

        public Room(Coordinate coordinate, Set<Room> nextRooms) {
            this.coordinate = coordinate;
            this.nextRooms = nextRooms;
        }

        public Coordinate coordinate() {
            return coordinate;
        }

        public Set<Room> nextRooms() {
            return nextRooms;
        }
    }

    private static List<String> branches(String regex) {
        char[] regexCharArray = regex.toCharArray();
        List<String> result = new ArrayList<>();
        int level = 0;
        StringBuilder currentElement = new StringBuilder();
        for (char c : regexCharArray) {
            if (c == '(') {
                level++;
            }
            if (c == ')') {
                level--;
            }
            if (c == '|' && level == 0) {
                result.add(currentElement.toString());
                currentElement = new StringBuilder();
            } else {
                currentElement.append(c);
            }
        }
        result.add(currentElement.toString());
        return result;
    }

    private static List<String> segments(String regex) {
        char[] regexCharArray = regex.toCharArray();
        List<String> result = new ArrayList<>();
        int level = 0;
        StringBuilder currentElement = new StringBuilder();
        for (char c : regexCharArray) {
            if (c == '(') {
                level++;
                if (level == 1) {
                    if (!currentElement.isEmpty()) {
                        result.add(currentElement.toString());
                        currentElement = new StringBuilder();
                    }
                    continue;
                }
            }
            if (c == ')') {
                level--;
                if (level == 0) {
                    result.add(currentElement.toString());
                    currentElement = new StringBuilder();
                    continue;
                }
            }
            currentElement.append(c);
        }
        if (!currentElement.isEmpty()) {
            result.add(currentElement.toString());
        }
        return result;
    }
}
