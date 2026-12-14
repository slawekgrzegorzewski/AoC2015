package com.adventofcode.y2019;

import com.adventofcode.utils.GraphSearch;
import com.adventofcode.y2019.input.Input;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class Day6 {
    private final Map<String, List<String>> orbits;


    public Day6() throws IOException {
        this.orbits = Input.day6();
    }

    long part1() {
        return sum(orbits, "COM", 0);
    }

    public long sum(Map<String, List<String>> orbits, String object, long depth) {
        return GraphSearch.bfs(object, parent -> orbits.getOrDefault(parent, List.of()))
                .values().stream()
                .mapToLong(distance -> depth + distance)
                .sum();
    }

    long part2() {
        List<String> you = GraphSearch.bfs(
                        "COM",
                        "YOU"::equals,
                        parent1 -> orbits.getOrDefault(parent1, List.of()))
                .map(GraphSearch.SearchResult::path)
                .orElse(List.of());
        List<String> santa = GraphSearch.bfs(
                        "COM",
                        "SAN"::equals,
                        parent -> orbits.getOrDefault(parent, List.of()))
                .map(GraphSearch.SearchResult::path)
                .orElse(List.of());
        long divergeDepth = 0;
        for (int i = 0; i < you.size(); i++) {
            if (!you.get(i).equals(santa.get(i))) {
                divergeDepth = i;
                break;
            }
        }
        return you.size() + santa.size() - divergeDepth * 2 - 2;
    }
}
