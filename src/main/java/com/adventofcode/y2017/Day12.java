package com.adventofcode.y2017;

import com.adventofcode.utils.GraphSearch;
import com.adventofcode.y2017.input.Input;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class Day12 {
    private final Map<Integer, List<Integer>> programsWithConnections;


    public Day12() throws IOException {
        this.programsWithConnections = Input.day12();
    }

    long part1() {
        return GraphSearch.bfs(0, programsWithConnections::get).size();
    }

    long part2() {
        return GraphSearch.connectedComponents(programsWithConnections.keySet(), programsWithConnections::get).size();
    }
}
