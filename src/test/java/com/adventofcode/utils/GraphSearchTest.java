package com.adventofcode.utils;

import com.adventofcode.utils.GraphSearch.NextNode;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GraphSearchTest {
    @Test
    void minimumSpanningTreeSelectsEdgesWithTheLowestTotalWeight() {
        Map<String, List<NextNode<String>>> graph = Map.of(
                "A", List.of(new NextNode<>("B", 3), new NextNode<>("C", 5)),
                "B", List.of(new NextNode<>("A", 3), new NextNode<>("C", -2), new NextNode<>("D", 8)),
                "C", List.of(new NextNode<>("A", 5), new NextNode<>("B", -2), new NextNode<>("D", 4)),
                "D", List.of(new NextNode<>("B", 8), new NextNode<>("C", 4))
        );

        var tree = GraphSearch.minimumSpanningTree(graph.keySet(), graph::get).orElseThrow();

        assertEquals(5, tree.cost());
        assertEquals(3, tree.edges().size());
        assertEquals(Set.of(Set.of("A", "B"), Set.of("B", "C"), Set.of("C", "D")),
                tree.edges().stream().map(edge -> Set.of(edge.from(), edge.to())).collect(Collectors.toSet()));
    }

    @Test
    void minimumSpanningTreeReturnsEmptyForDisconnectedNodes() {
        Map<String, List<NextNode<String>>> graph = Map.of(
                "A", List.of(new NextNode<>("outside", 1)),
                "B", List.of(new NextNode<>("outside", 1)),
                "outside", List.of(new NextNode<>("A", 1), new NextNode<>("B", 1))
        );

        assertEquals(Optional.empty(), GraphSearch.minimumSpanningTree(List.of("A", "B"), graph::get));
    }

    @Test
    void minimumSpanningTreeSucceedsForAnIsolatedVertex() {
        var tree = GraphSearch.minimumSpanningTree(List.of("A"), _ -> List.of()).orElseThrow();

        assertEquals(0, tree.cost());
        assertEquals(List.of(), tree.edges());
    }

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
