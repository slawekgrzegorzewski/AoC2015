package com.adventofcode.y2026;

import com.adventofcode.y2026.input.Input;

import java.io.IOException;
import java.util.*;

public class Day7 {
    private final LocationInstructions input;


    public Day7() throws IOException {
        Input.day7b();
        this.input = Input.day7();
        workInput();

        LocationInstructions day7a = Input.day7a();
        Map<String, Set<Object>> day7aInstructions = day7a.instructions();
        List<Set<String>> graphs = new ArrayList<>();
        while (!day7aInstructions.isEmpty()) {
            Set<String> graph = new HashSet<>();
            Set<String> toVisit = new HashSet<>();
            Map.Entry<String, Set<Object>> entry = day7aInstructions.entrySet().iterator().next();
            graph.add(entry.getKey());
            toVisit.add(entry.getKey());
            while (!toVisit.isEmpty()) {
                String node = toVisit.iterator().next();
                toVisit.remove(node);
                List<String> neighborous = findAllNeigbours(node, day7aInstructions);
                for (String n : neighborous) {
                    if (graph.add(n))
                        toVisit.add(n);
                }
            }
            graphs.add(graph);
            graph.forEach(day7aInstructions::remove);
        }
        boolean b = graphs.getLast().stream().anyMatch(e -> graphs.getFirst().contains(e));
        boolean c = graphs.getFirst().stream().anyMatch(e -> graphs.getLast().contains(e));
        Set<String> x = graphs.getFirst().contains("X") ? graphs.getFirst() : graphs.getLast();
        Set<String> shovel = graphs.getFirst().contains("SHOVEL") ? graphs.getFirst() : graphs.getLast();
        long b1 = x.stream().filter(e -> day7a.directLocations().containsKey(e)).count();
        long c1 = shovel.stream().filter(e -> day7a.directLocations().containsKey(e)).count();
        long b2 = x.stream().filter(e -> input.directLocations().containsKey(e)).count();
        long c2 = shovel.stream().filter(e -> input.directLocations().containsKey(e)).count();
        System.out.println("a");
    }

    private List<String> findAllNeigbours(String node, Map<String, Set<Object>> instructions) {
        return instructions.entrySet().stream()
                .filter(e -> {
                    if (e.getKey().equals(node)) return true;
                    for (Object o : e.getValue()) {
                        if (o instanceof BetweenInstruction(String first, String second)) {
                            if (first.equals(node) || second.equals(node)) return true;
                        }
                        if (o instanceof VectorFromInstruction(String from, int x, int y)) {
                            if (from.equals(node)) return true;
                        }
                        if (o instanceof OtherEndFromBetweenInstruction(String center, String otherEnd)) {
                            if (center.equals(node) || otherEnd.equals(node)) return true;
                        }
                    }
                    return false;
                })
                .map(entry -> {
                    List<String> allNeigbours = new ArrayList<>();
                    allNeigbours.add(entry.getKey());
                    for (Object o : entry.getValue()) {
                        if (o instanceof BetweenInstruction(String first, String second)) {
                            allNeigbours.add(first);
                            allNeigbours.add(second);
                        }
                        if (o instanceof VectorFromInstruction(String from, int x, int y)) {
                            allNeigbours.add(from);
                        }
                        if (o instanceof OtherEndFromBetweenInstruction(String center, String otherEnd)) {
                            allNeigbours.add(center);
                        }
                    }
                    return allNeigbours;
                })
                .flatMap(List::stream)
                .toList();
    }


    private void workInput() {
        List<List<String>> list1 = this.input.instructions.values()
                .stream()
                .map(e -> e.stream().filter(a -> a instanceof BetweenInstruction).toList())
                .filter(list -> list.size() == 2)
                .map(list -> {
                    BetweenInstruction first = (BetweenInstruction) list.getFirst();
                    BetweenInstruction last = (BetweenInstruction) list.getLast();
                    if (first.first().equals(last.first())) {
                        return List.of(first.second(), last.second());
                    } else if (first.first().equals(last.second())) {
                        return List.of(first.second(), last.first());
                    } else if (first.second().equals(last.first())) {
                        return List.of(first.first(), last.second());
                    } else if (first.second().equals(last.second())) {
                        return List.of(first.first(), last.first());
                    } else return List.<String>of();
                })
                .filter(l -> !l.isEmpty())
                .toList();
        list1.forEach(l -> merge(l.getFirst(), l.getLast()));
        merge("TQMQNC", "FSK");
        merge("DJN", "RHMN");
        list1 = input.instructions().values().stream()
                .map(l -> l.stream().filter(o -> o instanceof VectorFromInstruction).toList())
                .filter(l -> l.size() == 2)
                .map(l -> {
                    VectorFromInstruction first = (VectorFromInstruction) (l.getFirst());
                    VectorFromInstruction last = (VectorFromInstruction) (l.getLast());
                    if (first.x() == last.x() && first.y() == last.y()) {
                        return List.of(first.from(), last.from());
                    }
                    return List.<String>of();
                })
                .filter(l -> !l.isEmpty())
                .toList();
        list1.forEach(l -> merge(l.getFirst(), l.getLast()));
        merge("KKH", "NVTBGV");
        merge("QGFGCG", "WNRV");
        list1 = input.instructions().values().stream()
                .filter(l -> l.size() == 2)
                .filter(l -> l.stream().anyMatch(VectorFromInstruction.class::isInstance)
                        && l.stream().anyMatch(BetweenInstruction.class::isInstance))
                .map(l -> {
                    VectorFromInstruction vector = (VectorFromInstruction) (l.stream().filter(VectorFromInstruction.class::isInstance).findAny().orElseThrow());
                    BetweenInstruction between = (BetweenInstruction) (l.stream().filter(BetweenInstruction.class::isInstance).findAny().orElseThrow());
                    if(vector.from().equals(between.first())){
                        System.out.println("a");
                    }
                    if(vector.from().equals(between.second())){
                        System.out.println("b");
                    }
                    return List.<String>of();
                })
                .filter(l -> !l.isEmpty())
                .toList();
        list1.forEach(l -> merge(l.getFirst(), l.getLast()));


        var directLocations = input.directLocations();
        var instructions = input.instructions;
        int size = input.directLocations().size();
        int previousSize = 0;
        while (input.allLocations().size() != input.directLocations().size() && size != previousSize) {
            previousSize = input.directLocations().size();
            for (var entry : instructions.entrySet()) {
                if (directLocations.containsKey(entry.getKey())) {
                    continue;
                }
                for (Object o : entry.getValue()) {
                    if (o instanceof BetweenInstruction(String first1, String second1)) {
                        DirectLocation first = directLocations.getOrDefault(first1, null);
                        if (first == null) continue;
                        DirectLocation second = directLocations.getOrDefault(second1, null);
                        if (second == null) continue;
                        directLocations.put(
                                entry.getKey(),
                                new DirectLocation(
                                        Math.divideExact(first.x() + second.x(), 2),
                                        Math.divideExact(first.y() + second.y(), 2)
                                ));
                        break;
                    }
                    if (o instanceof VectorFromInstruction(String from, int x, int y)) {
                        DirectLocation first = directLocations.getOrDefault(from, null);
                        if (first == null) continue;
                        directLocations.put(
                                entry.getKey(),
                                new DirectLocation(
                                        first.x() + x,
                                        first.y() + y
                                ));
                        break;
                    }
                    if (o instanceof OtherEndFromBetweenInstruction(String center1, String otherEnd1)) {
                        DirectLocation center = directLocations.getOrDefault(center1, null);
                        if (center == null) continue;
                        DirectLocation otherEnd = directLocations.getOrDefault(otherEnd1, null);
                        if (otherEnd == null) continue;
                        directLocations.put(
                                entry.getKey(),
                                new DirectLocation(
                                        2 * center.x() - otherEnd.x(),
                                        2 * center.y() - otherEnd.y()
                                ));
                        break;
                    }
                    throw new IllegalStateException();
                }
            }
            size = input.directLocations().size();
        }
    }

    private void merge(String firstId, String secondId) {
        Set<Object> first = this.input.instructions().getOrDefault(firstId, new HashSet<>());
        Set<Object> second = this.input.instructions().getOrDefault(secondId, new HashSet<>());
        first.addAll(second);
        this.input.instructions.put(firstId, first);
        this.input.instructions.remove(secondId);
        this.input.instructions.values().forEach(v -> {
            List<Object> toAdd = new ArrayList<>();
            List<Object> toRemove = new ArrayList<>();
            for (Object o : v) {
                if (o instanceof BetweenInstruction(String first1, String second1)) {
                    if (first1.equals(secondId)) {
                        toRemove.add(o);
                        toAdd.add(new BetweenInstruction(firstId, second1));
                    }
                    if (second1.equals(secondId)) {
                        toRemove.add(o);
                        toAdd.add(new BetweenInstruction(first1, firstId));
                    }
                }
                if (o instanceof VectorFromInstruction(String from, int x, int y)) {
                    if (from.equals(secondId)) {
                        toRemove.add(o);
                        toAdd.add(new VectorFromInstruction(firstId, x, y));
                    }
                }
                if (o instanceof OtherEndFromBetweenInstruction(String center1, String otherEnd1)) {
                    if (center1.equals(secondId)) {
                        toRemove.add(o);
                        toAdd.add(new OtherEndFromBetweenInstruction(firstId, otherEnd1));
                    }
                    if (otherEnd1.equals(secondId)) {
                        toRemove.add(o);
                        toAdd.add(new OtherEndFromBetweenInstruction(center1, firstId));
                    }
                }
            }
            v.removeAll(toRemove);
            v.addAll(toAdd);
        });
    }

    String part1() {
        DirectLocation shovel = input.directLocations().get("SHOVEL");
        return shovel.x() + "," + shovel.y();
    }

    String part2() {
        DirectLocation x = input.directLocations().get("X");
        return x.x() + "," + x.y();
    }

    public record DirectLocation(int x, int y) {

    }

    public record BetweenInstruction(String first, String second) {

    }

    public record VectorFromInstruction(String from, int x, int y) {

    }

    public record OtherEndFromBetweenInstruction(String center, String otherEnd) {
    }

    public record LocationInstructions(
            Set<String> allLocations,
            Map<String, DirectLocation> directLocations,
            Map<String, Set<Object>> instructions
    ) {
    }
}
