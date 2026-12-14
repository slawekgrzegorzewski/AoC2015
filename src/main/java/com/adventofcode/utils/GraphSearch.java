package com.adventofcode.utils;

import java.math.BigInteger;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToLongFunction;

public final class GraphSearch {

    public record NextNode<T>(T node, long weight) {
        public NextNode {
            Objects.requireNonNull(node);
        }
    }

    private GraphSearch() {
    }

    @FunctionalInterface
    public interface NextNodes<T> {
        Iterable<NextNode<T>> nextNodes(T node);
    }

    public record SearchResult<T>(List<T> path, long cost) {
        public SearchResult {
            path = List.copyOf(path);
        }
    }

    public record TreeEdge<T>(T from, T to, long weight) {
    }

    public record SpanningTree<T>(List<TreeEdge<T>> edges, long cost) {
        public SpanningTree {
            edges = List.copyOf(edges);
        }
    }

    public static <T> Optional<SearchResult<T>> dijkstra(T start, Predicate<? super T> isGoal,
                                                         NextNodes<T> nextNodes) {
        return aStar(start, isGoal, nextNodes, _ -> 0);
    }

    public static <T> Map<T, Long> dijkstra(T start, NextNodes<T> nextNodes) {
        return aStar(start, nextNodes, _ -> 0);
    }

    public static <T> Optional<SearchResult<T>> bfs(T start,
                                                    Predicate<? super T> isGoal,
                                                    Function<? super T, ? extends Iterable<? extends T>> neighbors) {
        Objects.requireNonNull(isGoal);
        return searchBreadthFirst(start, isGoal, neighbors, new HashMap<>());
    }

    public static <T> Map<T, Integer> bfs(T start, Function<? super T, ? extends Iterable<? extends T>> neighbors) {
        var distances = new HashMap<T, Integer>();
        searchBreadthFirst(start, null, neighbors, distances);
        return Map.copyOf(distances);
    }

    public static <T> List<Set<T>> connectedComponents(
            Collection<? extends T> nodes, Function<? super T, ? extends Iterable<? extends T>> neighbors) {
        Objects.requireNonNull(neighbors);
        var remaining = new HashSet<T>(nodes);
        var components = new ArrayList<Set<T>>();
        for (T start : nodes) {
            if (!remaining.contains(start)) {
                continue;
            }
            Set<T> component = bfs(start, node -> {
                var candidates = new ArrayList<T>();
                for (T neighbor : neighbors.apply(node)) {
                    if (remaining.contains(neighbor)) {
                        candidates.add(neighbor);
                    }
                }
                return candidates;
            }).keySet();
            components.add(component);
            remaining.removeAll(component);
        }
        return List.copyOf(components);
    }

    public static <T> Optional<SpanningTree<T>> minimumSpanningTree(Collection<? extends T> nodes,
                                                                   NextNodes<T> nextNodes) {
        Objects.requireNonNull(nextNodes);
        var remaining = new HashSet<T>(nodes);
        if (remaining.isEmpty()) {
            return Optional.of(new SpanningTree<>(List.of(), 0));
        }

        T current = remaining.iterator().next();
        remaining.remove(current);
        var frontier = new PriorityQueue<>(Comparator.comparingLong(TreeEdge<T>::weight));
        var tree = new ArrayList<TreeEdge<T>>();
        BigInteger cost = BigInteger.ZERO;
        while (!remaining.isEmpty()) {
            for (var edge : nextNodes.nextNodes(current)) {
                if (remaining.contains(edge.node())) {
                    frontier.add(new TreeEdge<>(current, edge.node(), edge.weight()));
                }
            }

            TreeEdge<T> next;
            do {
                next = frontier.poll();
                if (next == null) {
                    return Optional.empty();
                }
            } while (!remaining.remove(next.to()));

            tree.add(next);
            cost = cost.add(BigInteger.valueOf(next.weight()));
            current = next.to();
        }
        return Optional.of(new SpanningTree<>(tree, cost.longValueExact()));
    }

    public static <T> Optional<SearchResult<T>> dfs(T start, Predicate<? super T> isGoal,
                                                    NextNodes<T> nextNodes) {
        Objects.requireNonNull(start);
        Objects.requireNonNull(isGoal);
        Objects.requireNonNull(nextNodes);

        var root = new PathStep<>(start, 0, null);
        if (isGoal.test(start)) {
            return Optional.of(root.toResult());
        }

        var visited = new HashSet<T>();
        var stack = new ArrayDeque<DfsFrame<T>>();
        visited.add(start);
        stack.push(new DfsFrame<>(root, nextNodes.nextNodes(start).iterator()));
        while (!stack.isEmpty()) {
            var frame = stack.peek();
            if (!frame.edges().hasNext()) {
                stack.pop();
                continue;
            }

            var edge = frame.nextEdge();
            if (visited.add(edge.node())) {
                var step = frame.step().extend(edge);
                if (isGoal.test(step.node())) {
                    return Optional.of(step.toResult());
                }
                stack.push(new DfsFrame<>(step, nextNodes.nextNodes(step.node()).iterator()));
            }
        }
        return Optional.empty();
    }

    public static <T> Map<T, Long> dfs(T start, NextNodes<T> nextNodes) {
        Objects.requireNonNull(start);
        Objects.requireNonNull(nextNodes);

        var depths = new HashMap<T, Long>();
        var stack = new ArrayDeque<DfsFrame<T>>();
        depths.put(start, 0L);
        stack.push(new DfsFrame<>(new PathStep<>(start, 0, null), nextNodes.nextNodes(start).iterator()));
        while (!stack.isEmpty()) {
            var frame = stack.peek();
            if (!frame.edges().hasNext()) {
                stack.pop();
                continue;
            }

            var edge = frame.nextEdge();
            long depth = frame.step().cost() + 1;
            if (depths.putIfAbsent(edge.node(), depth) == null) {
                var step = new PathStep<>(edge.node(), depth, null);
                stack.push(new DfsFrame<>(step, nextNodes.nextNodes(step.node()).iterator()));
            }
        }
        return Map.copyOf(depths);
    }

    public static <T> Optional<SearchResult<T>> aStar(T start,
                                                      Predicate<? super T> isGoal,
                                                      NextNodes<T> nextNodes,
                                                      ToLongFunction<? super T> heuristic) {
        Objects.requireNonNull(isGoal);
        return searchByPriority(start, isGoal, nextNodes, heuristic, new HashMap<>());
    }

    public static <T> Map<T, Long> aStar(T start,
                                         NextNodes<T> nextNodes,
                                         ToLongFunction<? super T> heuristic) {
        var bestCosts = new HashMap<T, Long>();
        searchByPriority(start, null, nextNodes, heuristic, bestCosts);
        return Map.copyOf(bestCosts);
    }

    private static <T> Optional<SearchResult<T>> searchBreadthFirst(
            T start, Predicate<? super T> isGoal,
            Function<? super T, ? extends Iterable<? extends T>> neighbors, Map<T, Integer> distances) {
        Objects.requireNonNull(start);
        Objects.requireNonNull(neighbors);

        if (isGoal != null && isGoal.test(start)) {
            return Optional.of(new SearchResult<>(List.of(start), 0));
        }

        var parents = isGoal == null ? null : new HashMap<T, T>();
        var queue = new ArrayDeque<T>();
        distances.put(start, 0);
        queue.addLast(start);

        while (!queue.isEmpty()) {
            T node = queue.removeFirst();
            int nextDistance = distances.get(node) + 1;
            for (T neighbor : neighbors.apply(node)) {
                if (distances.putIfAbsent(neighbor, nextDistance) != null) {
                    continue;
                }
                if (isGoal != null) {
                    parents.put(neighbor, node);
                    if (isGoal.test(neighbor)) {
                        var path = new ArrayList<T>();
                        for (T step = neighbor; step != null; step = parents.get(step)) {
                            path.add(step);
                        }
                        return Optional.of(new SearchResult<>(path.reversed(), nextDistance));
                    }
                }
                queue.addLast(neighbor);
            }
        }
        return Optional.empty();
    }

    private static <T> Optional<SearchResult<T>> searchByPriority(T start,
                                                                  Predicate<? super T> isGoal,
                                                                  NextNodes<T> nextNodes,
                                                                  ToLongFunction<? super T> heuristic,
                                                                  Map<T, Long> bestCosts) {
        Objects.requireNonNull(start);
        Objects.requireNonNull(nextNodes);
        Objects.requireNonNull(heuristic);

        var queue = new PriorityQueue<>(Comparator.comparingLong(QueueEntry<T>::priority));
        bestCosts.put(start, 0L);
        queue.add(new QueueEntry<>(new PathStep<>(start, 0, null), heuristic.applyAsLong(start)));

        while (!queue.isEmpty()) {
            var current = queue.remove().step();
            if (current.cost() != bestCosts.get(current.node())) {
                continue;
            }
            if (isGoal != null && isGoal.test(current.node())) {
                return Optional.of(current.toResult());
            }

            for (var edge : nextNodes.nextNodes(current.node())) {
                Long cost = relaxEdge(current.cost(), edge, bestCosts);
                if (cost != null) {
                    long priority = Math.addExact(cost, heuristic.applyAsLong(edge.node()));
                    var step = new PathStep<>(edge.node(), cost, isGoal == null ? null : current);
                    queue.add(new QueueEntry<>(step, priority));
                }
            }
        }
        return Optional.empty();
    }

    private static <T> Long relaxEdge(long currentCost, NextNode<T> edge, Map<T, Long> bestCosts) {
        if (edge.weight() < 0) {
            throw new IllegalArgumentException("Negative edge weight: " + edge.weight());
        }
        long cost = Math.addExact(currentCost, edge.weight());
        Long bestCost = bestCosts.get(edge.node());
        if (bestCost != null && cost >= bestCost) {
            return null;
        }
        bestCosts.put(edge.node(), cost);
        return cost;
    }

    private record PathStep<T>(T node, long cost, PathStep<T> previous) {
        PathStep<T> extend(NextNode<T> edge) {
            return new PathStep<>(edge.node(), Math.addExact(cost, edge.weight()), this);
        }

        SearchResult<T> toResult() {
            var nodes = new ArrayList<T>();
            for (var step = this; step != null; step = step.previous()) {
                nodes.add(step.node());
            }
            return new SearchResult<>(nodes.reversed(), cost);
        }
    }

    private record DfsFrame<T>(PathStep<T> step, Iterator<NextNode<T>> edges) {
        NextNode<T> nextEdge() {
            var edge = edges.next();
            if (edge.weight() != 1) {
                throw new IllegalArgumentException("DFS requires edge weight 1, got " + edge.weight());
            }
            return edge;
        }
    }

    private record QueueEntry<T>(PathStep<T> step, long priority) {
    }
}
