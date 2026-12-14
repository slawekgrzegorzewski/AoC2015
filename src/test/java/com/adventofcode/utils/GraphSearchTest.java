package com.adventofcode.utils;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GraphSearchTest {
    @Test
    void connectedComponentsIncludeIsolatedNodesAndIgnoreNeighborsOutsideTheInput() {
        Map<String, List<String>> graph = Map.of(
                "A", List.of("B", "outside"),
                "B", List.of("A"),
                "C", List.of("outside"),
                "D", List.of("D"),
                "outside", List.of("A", "C")
        );

        assertEquals(List.of(Set.of("A", "B"), Set.of("C"), Set.of("D")),
                GraphSearch.connectedComponents(List.of("A", "C", "B", "D", "A"), graph::get));
    }

    @Test
    void connectedComponentsReturnsNoComponentsForAnEmptyGraph() {
        assertEquals(List.of(), GraphSearch.connectedComponents(List.<String>of(), _ -> {
            throw new AssertionError("There are no nodes to visit");
        }));
    }

    @Test
    void bfsReturnsShortestPathToAnyMatchingGoal() {
        Map<String, List<String>> graph = Map.of(
                "A", List.of("B", "C"),
                "B", List.of("D"),
                "C", List.of("near goal"),
                "D", List.of("far goal"),
                "near goal", List.of(),
                "far goal", List.of()
        );

        assertEquals(Optional.of(new GraphSearch.SearchResult<>(List.of("A", "C", "near goal"), 2)),
                GraphSearch.bfs("A", node -> node.endsWith("goal"), graph::get));
    }

    @Test
    void bfsReturnsZeroCostWhenStartMatchesGoal() {
        assertEquals(Optional.of(new GraphSearch.SearchResult<>(List.of("A"), 0)),
                GraphSearch.bfs("A", "A"::equals, _ -> {
                    throw new AssertionError("The goal should not be expanded");
                }));
    }

    @Test
    void bfsStopsWhenGoalIsDiscovered() {
        assertEquals(Optional.of(new GraphSearch.SearchResult<>(List.of("A", "C"), 1)),
                GraphSearch.bfs("A", "C"::equals, node -> {
                    if (node.equals("A")) {
                        return List.of("B", "C");
                    }
                    throw new AssertionError("The goal was already discovered");
                }));
    }

    @Test
    void bfsReturnsEmptyWhenNoReachableNodeMatchesGoal() {
        Map<String, List<String>> graph = Map.of("A", List.of("B"), "B", List.of("A"));

        assertEquals(Optional.empty(), GraphSearch.bfs("A", "C"::equals, graph::get));
    }

    @Test
    void bfsReturnsMinimumDistancesToReachableNodes() {
        Map<String, List<String>> graph = Map.of(
                "A", List.of("B", "C"),
                "B", List.of("C"),
                "C", List.of("A", "D"),
                "D", List.of(),
                "E", List.of()
        );

        assertEquals(Map.of("A", 0, "B", 1, "C", 1, "D", 2), GraphSearch.bfs("A", graph::get));
    }
}
