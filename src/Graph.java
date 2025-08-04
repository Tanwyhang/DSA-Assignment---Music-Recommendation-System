package src;
import java.util.*;

/**
 * Graph class implementing the heterogeneous graph structure
 * Supports users, songs, artists, and genres as nodes
 */
public class Graph {
    private final Map<String, Node> nodes;
    private final Map<String, List<Neighbor>> adjacencyList;
    
    public Graph() {
        this.nodes = new HashMap<>();
        this.adjacencyList = new HashMap<>();
    }
    
    // Add node to graph
    public void addNode(Node node) {
        nodes.put(node.getNodeId(), node);
        adjacencyList.put(node.getNodeId(), new ArrayList<>());
    }
    
    // Add edge to graph (undirected)
    public void addEdge(Edge edge) {
        String fromId = edge.getFromNode();
        String toId = edge.getToNode();
        double weight = edge.getWeight();
        String edgeType = edge.getEdgeType();
        
        // Add edge in both directions for undirected graph
        adjacencyList.get(fromId).add(new Neighbor(toId, weight, edgeType));
        adjacencyList.get(toId).add(new Neighbor(fromId, weight, edgeType));
    }
    
    // Getters
    public Map<String, Node> getNodes() { return nodes; }
    public Map<String, List<Neighbor>> getAdjacencyList() { return adjacencyList; }
    public Node getNode(String nodeId) { return nodes.get(nodeId); }
    public List<Neighbor> getNeighbors(String nodeId) { 
        return adjacencyList.getOrDefault(nodeId, new ArrayList<>());
    }
}
