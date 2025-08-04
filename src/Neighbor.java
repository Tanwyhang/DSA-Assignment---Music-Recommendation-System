package src;
/**
 * Neighbor class for adjacency list representation
 * Represents a neighboring node with edge weight and type information
 */
public class Neighbor {
    private final String nodeId;
    private final double weight;
    private final String edgeType;
    
    public Neighbor(String nodeId, double weight, String edgeType) {
        this.nodeId = nodeId;
        this.weight = weight;
        this.edgeType = edgeType;
    }
    
    // Getters
    public String getNodeId() { return nodeId; }
    public double getWeight() { return weight; }
    public String getEdgeType() { return edgeType; }
}
