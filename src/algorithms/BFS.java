package algorithms;

import datastructures.Graph;
import datastructures.Graph.EdgeNode;
import datastructures.Queue;


public class BFS {

    /**
     * Executes BFS traversal starting from a given area name.
     * Displays the order in which areas are discovered.
     */
    public static void traverse(Graph graph, String startAreaName) {
        int startIndex = graph.getVertexIndex(startAreaName);
        if (startIndex == -1) {
            System.out.printf("  [Error] Starting area '%s' not found in service center map.%n", startAreaName);
            return;
        }

        int totalVertices = graph.getVertexCount();
        boolean[] visited = new boolean[totalVertices];
        int[] distanceHops = new int[totalVertices];

        Queue<Integer> queue = new Queue<>();

        // Initialize start vertex
        visited[startIndex] = true;
        distanceHops[startIndex] = 0;
        queue.enqueue(startIndex);

        System.out.println("=================================================");
        System.out.printf("  BFS TRAVERSAL STARTING FROM: '%s'%n", startAreaName);
        System.out.println("  (Explores nearby zones level-by-level using FIFO Queue)");
        System.out.println("=================================================");

        int step = 1;
        while (!queue.isEmpty()) {
            int current = queue.dequeue();
            String currentName = graph.getVertexName(current);

            System.out.printf("  Step %d: Visited [%s] (Zone Hops from start: %d)%n",
                    step++, currentName, distanceHops[current]);

            // Explore all adjacent neighbors using custom adjacency list
            EdgeNode neighbor = graph.getNeighbors(current);
            while (neighbor != null) {
                int nextVertex = neighbor.targetVertex;
                if (!visited[nextVertex]) {
                    visited[nextVertex] = true;
                    distanceHops[nextVertex] = distanceHops[current] + 1;
                    queue.enqueue(nextVertex);
                    System.out.printf("          -> Discovered adjacent: '%s' (%dm away)%n",
                            graph.getVertexName(nextVertex), neighbor.distanceMeters);
                }
                neighbor = neighbor.next;
            }
        }

        System.out.println("=================================================");
        System.out.println("  BFS Traversal Completed! All connected zones reached.");
        System.out.println("  Algorithm Time Complexity: O(V + E) | Space: O(V)");
        System.out.println("=================================================");
    }
}
