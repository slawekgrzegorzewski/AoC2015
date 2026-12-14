package com.adventofcode.y2015;

import com.adventofcode.utils.Utils.Permutations;
import com.adventofcode.y2015.input.Input;

import java.io.IOException;
import java.util.*;

public class Day9 {

    private final Permutations.Extrema<String> minAndMaxDistances;

    public Day9() throws IOException {
        minAndMaxDistances = findMinAndMaxDistances(Input.day9());
    }

    long part1() {
        print(minAndMaxDistances.minimum().values());
        return minAndMaxDistances.minimum().score();
    }

    long part2() {
        print(minAndMaxDistances.maximum().values());
        return minAndMaxDistances.maximum().score();
    }

    private Permutations.Extrema<String> findMinAndMaxDistances(Map<Input.StringPair, Integer> graph) {
        List<String> nodes = new ArrayList<>();
        graph.keySet().forEach(key -> {
            if (!nodes.contains(key.first())) nodes.add(key.first());
            if (!nodes.contains(key.second())) nodes.add(key.second());
        });
        return Permutations.findExtrema(nodes, route -> calculateDistance(route, graph)).orElseThrow();
    }

    private OptionalLong calculateDistance(List<String> nodes, Map<Input.StringPair, Integer> graph) {
        long distance = 0;
        for (int i = 0; i < nodes.size() - 1; i++) {
            String from = nodes.get(i);
            String to = nodes.get(i + 1);
            Input.StringPair keyOne = new Input.StringPair(from, to);
            Input.StringPair keyTwo = new Input.StringPair(to, from);
            if (graph.containsKey(keyOne))
                distance += graph.get(keyOne);
            else if (graph.containsKey(keyTwo))
                distance += graph.get(keyTwo);
            else return OptionalLong.empty();
        }
        return OptionalLong.of(distance);
    }

    private void print(List<String> nodes) {
        System.out.println(String.join(" -> ", nodes));
    }
}
