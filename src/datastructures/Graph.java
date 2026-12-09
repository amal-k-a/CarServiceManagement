package datastructures;

/**
 * Custom Graph Implementation using an Adjacency List.
 * 
 * Represents physical layout and navigation paths across Service Center areas:
 * - Entry Gate
 * - Inspection Area
 * - Service Bay
 * - Spare Parts Area
 * - Washing Area
 * - Billing Counter
 * - Delivery Area
 * 
 * Time Complexities (Viva reference):
 * - Add Vertex: O(1)
 * - Add Edge:   O(1)
 * - Space Complexity: O(V + E)
 */
public class Graph {

    /**
     * Node representing an edge in the adjacency list.
     */
    public static class EdgeNode {
        public int targetVertex;
        public int distanceMeters;
        public EdgeNode next;

        public EdgeNode(int targetVertex, int distanceMeters, EdgeNode next) {
            this.targetVertex = targetVertex;
            this.distanceMeters = distanceMeters;
            this.next = next;
        }
    }

    private final String[] vertexNames;
    private final EdgeNode[] adjList;
    private int vertexCount;
    private final int maxVertices;

    public Graph(int maxVertices) {
        this.maxVertices = maxVertices;
        this.vertexNames = new String[maxVertices];
        this.adjList = new EdgeNode[maxVertices];
        this.vertexCount = 0;
    }

    /**
     * Adds a new area/vertex to the graph.
     * @return Index of the vertex, or -1 if capacity exceeded.
     */
    public int addVertex(String name) {
        if (vertexCount >= maxVertices) {
            System.err.println("Graph vertex capacity reached.");
            return -1;
        }
        int existing = getVertexIndex(name);
        if (existing != -1) {
            return existing;
        }
        int idx = vertexCount;
        vertexNames[idx] = name;
        adjList[idx] = null;
        vertexCount++;
        return idx;
    }

    /**
     * Adds an undirected (bidirectional) path between two areas with distance in meters.
     */
    public void addEdge(String fromName, String toName, int distanceMeters) {
        int u = addVertex(fromName);
        int v = addVertex(toName);
        if (u == -1 || v == -1) return;

        // Add u -> v
        adjList[u] = new EdgeNode(v, distanceMeters, adjList[u]);
        // Add v -> u (bidirectional roadway/pathway)
        adjList[v] = new EdgeNode(u, distanceMeters, adjList[v]);
    }

    public int getVertexIndex(String name) {
        if (name == null) return -1;
        for (int i = 0; i < vertexCount; i++) {
            if (vertexNames[i].equalsIgnoreCase(name.trim())) {
                return i;
            }
        }
        return -1;
    }

    public String getVertexName(int index) {
        if (index >= 0 && index < vertexCount) {
            return vertexNames[index];
        }
        return "Unknown";
    }

    public EdgeNode getNeighbors(int index) {
        if (index >= 0 && index < vertexCount) {
            return adjList[index];
        }
        return null;
    }

    public int getVertexCount() {
        return vertexCount;
    }

    /**
     * Builds standard Service Center layout graph.
     */
    public static Graph buildDefaultServiceCenterMap() {
        Graph g = new Graph(15);
        // Connecting areas per specification:
        // Entry Gate <-> Inspection Area (20m)
        g.addEdge("Entry Gate", "Inspection Area", 20);
        // Inspection Area <-> Service Bay (35m)
        g.addEdge("Inspection Area", "Service Bay", 35);
        // Inspection Area <-> Spare Parts Area (25m)
        g.addEdge("Inspection Area", "Spare Parts Area", 25);
        // Service Bay <-> Spare Parts Area (15m)
        g.addEdge("Service Bay", "Spare Parts Area", 15);
        // Service Bay <-> Washing Area (30m)
        g.addEdge("Service Bay", "Washing Area", 30);
        // Washing Area <-> Billing Counter (20m)
        g.addEdge("Washing Area", "Billing Counter", 20);
        // Billing Counter <-> Delivery Area (15m)
        g.addEdge("Billing Counter", "Delivery Area", 15);
        // Delivery Area <-> Entry Gate (40m perimeter path)
        g.addEdge("Delivery Area", "Entry Gate", 40);

        return g;
    }

    /**
     * Prints the adjacency list representation of the graph.
     */
    public void displayGraph() {
        System.out.println("=================================================");
        System.out.println("   SERVICE CENTER NAVIGATION MAP (ADJACENCY LIST)");
        System.out.println("=================================================");
        for (int i = 0; i < vertexCount; i++) {
            System.out.printf(" [%d] %-18s -> ", i, vertexNames[i]);
            EdgeNode curr = adjList[i];
            if (curr == null) {
                System.out.println("(No connected paths)");
            } else {
                StringBuilder sb = new StringBuilder();
                while (curr != null) {
                    sb.append(vertexNames[curr.targetVertex])
                      .append(" (")
                      .append(curr.distanceMeters)
                      .append("m)");
                    if (curr.next != null) sb.append(" -> ");
                    curr = curr.next;
                }
                System.out.println(sb);
            }
        }
        System.out.println("=================================================");
    }
}
