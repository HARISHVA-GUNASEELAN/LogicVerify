package com.logicverify.simulation;

import com.logicverify.circuit.*;
import java.util.*;

public class TopologicalSorter {

    public List<String> sort(Circuit circuit) {

        Map<String, Integer> indegree = new HashMap<>();

        Queue<String> queue = new ArrayDeque<>();

        List<String> sortedOrder = new ArrayList<>();

        // Step 1: Calculate indegree
        for (CircuitNode node : circuit.getNodes()) {

            String id = node.getId();

            indegree.put(
                id,
                circuit.getIncomingConnections(id).size()
            );
        }

        // Step 2: Enqueue nodes with zero indegree
        for (CircuitNode node : circuit.getNodes()) {

            String id = node.getId();

            if (indegree.get(id) == 0) {
                queue.offer(id);
            }
        }

        // Step 3: Process the queue
        while (!queue.isEmpty()) {

            String current = queue.poll();

            sortedOrder.add(current);

            for (Connection connection :
                    circuit.getOutgoingConnections(current)) {

                String neighbor =
                    connection.getDestinationId();

                indegree.put(
                    neighbor,
                    indegree.get(neighbor) - 1
                );

                if (indegree.get(neighbor) == 0) {
                    queue.offer(neighbor);
                }
            }
        }

        // Step 4: Detect cycles
        if (sortedOrder.size() != circuit.getNodeCount()) {

            throw new IllegalStateException(
                "Cycle detected in the circuit"
            );
        }

        return sortedOrder;
    }
}
