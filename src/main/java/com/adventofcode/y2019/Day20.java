package com.adventofcode.y2019;

import com.adventofcode.utils.GraphSearch;
import com.adventofcode.utils.plane.CharGrid;
import com.adventofcode.utils.plane.Coordinate;
import com.adventofcode.utils.plane.Vector;
import com.adventofcode.y2019.input.Input;

import java.io.IOException;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Day20 {
    private final CharGrid map;
    private Coordinate entry;
    private Coordinate exit;
    private final Map<String, Portal> portals = new HashMap<>();
    private final Map<Coordinate, String> coordinateToPortal = new HashMap<>();

    public Day20() throws IOException {
        this.map = Input.day20();
        Map<String, Set<Coordinate>> portalsGrouped = new HashMap<>();
        Set<Coordinate> visitedPortalLabels = new HashSet<>();
        for (int y = 0; y < map.getHeight(); y++) {
            for (int x = 0; x < map.getWidth(); x++) {
                Coordinate coordinate = new Coordinate(x, y);
                if (visitedPortalLabels.contains(coordinate)) {
                    continue;
                }
                char firstLabelLetter = map.getValue(coordinate).orElseThrow();
                if (isUpperCaseLetter(firstLabelLetter)) {
                    Coordinate secondLetterPosition = coordinate.surroundings()
                            .filter(n -> map.getValue(n).filter(this::isUpperCaseLetter).isPresent())
                            .findAny()
                            .orElseThrow();
                    visitedPortalLabels.add(coordinate);
                    visitedPortalLabels.add(secondLetterPosition);
                    char secondLabelLetter = map.getValue(secondLetterPosition).orElseThrow();
                    char[] letters = new char[]{firstLabelLetter, secondLabelLetter};
                    String portalDescription = new String(letters);
                    Coordinate portalPosition = secondLetterPosition.add(new Vector(coordinate, secondLetterPosition));
                    if (map.getValue(portalPosition).filter(c -> c == '.').isEmpty()) {
                        portalPosition = coordinate.add(new Vector(secondLetterPosition, coordinate));
                        if (map.getValue(portalPosition).filter(c -> c == '.').isEmpty()) {
                            throw new RuntimeException();
                        }
                    }
                    if (firstLabelLetter == 'A' && secondLabelLetter == 'A') {
                        this.entry = portalPosition;
                    } else if (firstLabelLetter == 'Z' && secondLabelLetter == 'Z') {
                        this.exit = portalPosition;
                    } else {
                        portalsGrouped.computeIfAbsent(portalDescription, _ -> new HashSet<>()).add(portalPosition);
                    }
                }
            }
        }
        portalsGrouped.forEach((label, locations) -> {
            if (locations.size() != 2)
                throw new RuntimeException();
            Iterator<Coordinate> iterator = locations.iterator();
            Coordinate first = iterator.next();
            Coordinate second = iterator.next();
            Coordinate inner, outer;
            if (first.x() == 2 || first.y() == 2 || first.x() == map.getWidth() - 3 || first.y() == map.getHeight() - 3) {
                inner = second;
                outer = first;
            } else {
                inner = first;
                outer = second;
            }
            portals.put(label, new Portal(inner, outer));
            coordinateToPortal.put(inner, label);
            coordinateToPortal.put(outer, label);
        });
    }

    long part1() {
        return GraphSearch.dijkstra(
                        this.entry,
                        this.exit::equals,
                        n -> n.surroundings()
                                .filter(c -> map.getValue(c).filter(c1 -> c1 == '.').isPresent())
                                .map(c -> {
                                    Coordinate nextStep = transferToTheOtherEndIfPortal(c);
                                    return new GraphSearch.NextNode<>(nextStep, nextStep.equals(c) ? 1 : 2);
                                })
                                .toList())
                .orElseThrow()
                .cost();
    }

    long part2() {
        HashMap<Coordinate, Map<Coordinate, Long>> distances = coordinateToPortal.keySet()
                .stream()
                .collect(Collectors.toMap(
                        Function.identity(),
                        this::dijkstraToAllPortals,
                        (_, _) -> {
                            throw new RuntimeException();
                        },
                        HashMap::new
                ));
        distances.put(this.entry, dijkstraToAllPortals(this.entry));
        distances.put(this.exit, dijkstraToAllPortals(this.exit));


        return GraphSearch.aStar(
                        new Node(this.entry, 1),
                        new Node(this.exit, 1)::equals,
                        n -> distances.get(n.coordinate())
                                .entrySet()
                                .stream()
                                .filter(entry -> n.mazeLevel() == 1
                                        ? isValidLevelOneLabeledPoint(entry.getKey())
                                        : isValidNonLevelOneLabeledPoint(entry.getKey()))
                                .map(c -> {
                                    Coordinate nextStep = transferToTheOtherEndIfPortal(c.getKey());
                                    int level = n.mazeLevel();
                                    int levelAdjustment = 0;
                                    if (isInnerPortal(c.getKey())) {
                                        levelAdjustment = 1;
                                    } else if (!this.entry.equals(c.getKey()) && !this.exit.equals(c.getKey())) {
                                        levelAdjustment = -1;
                                    }
                                    return new GraphSearch.NextNode<>(new Node(nextStep, level + levelAdjustment), c.getValue() + Math.abs(levelAdjustment));
                                })
                                .toList(),
                        n -> 2L * (n.mazeLevel() - 1))
                .orElseThrow()
                .cost();
    }

    public Map<Coordinate, Long> dijkstraToAllPortals(Coordinate from) {
        Map<Coordinate, Long> dijkstra = new HashMap<>(GraphSearch.dijkstra(
                from,
                n -> n.surroundings()
                        .filter(c -> map.getValue(c).filter(c1 -> c1 == '.').isPresent())
                        .map(c -> new GraphSearch.NextNode<>(c, 1))
                        .toList()));
        dijkstra
                .entrySet()
                .removeIf(entry ->
                        !(coordinateToPortal.containsKey(entry.getKey()) || entry.getKey().equals(this.entry) || entry.getKey().equals(this.exit))
                                || entry.getKey().equals(from));
        return dijkstra;
    }


    private Coordinate transferToTheOtherEndIfPortal(Coordinate c) {
        return portals.getOrDefault(
                        coordinateToPortal.getOrDefault(c, ""),
                        new Portal(c, c))
                .otherEnd(c);
    }

    private boolean isValidNonLevelOneLabeledPoint(Coordinate coordinate) {
        return !coordinate.equals(this.entry) && !coordinate.equals(this.exit);
    }

    private boolean isValidLevelOneLabeledPoint(Coordinate coordinate) {
        return isInnerPortal(coordinate) || coordinate.equals(this.exit) || coordinate.equals(this.entry);
    }

    private boolean isInnerPortal(Coordinate key) {
        return !key.equals(this.entry) && !key.equals(this.exit) && portals.get(coordinateToPortal.get(key)).inner().equals(key);
    }

    private boolean isUpperCaseLetter(Character character) {
        return character >= 'A' && character <= 'Z';
    }

    public record Node(Coordinate coordinate, int mazeLevel) {

    }

    public record Portal(Coordinate inner, Coordinate outer) {
        public Coordinate otherEnd(Coordinate thisEnd) {
            if (thisEnd.equals(inner)) {
                return outer;
            }
            return inner;
        }
    }
}
