package src;
/**
 * Edge class representing connections between nodes
 * Supports different edge types: LISTENS_TO, CREATED_BY, BELONGS_TO, SIMILAR_TO
 */
public class Edge {
    private final String fromNode;
    private final String toNode;
    private final double weight;
    private final String edgeType; // "LISTENS_TO", "CREATED_BY", "BELONGS_TO", "SIMILAR_TO"
    
    public Edge(String fromNode, String toNode, double weight, String edgeType) {
        this.fromNode = fromNode;
        this.toNode = toNode;
        this.weight = weight;
        this.edgeType = edgeType;
    }
    
    // Getters
    public String getFromNode() { return fromNode; }
    public String getToNode() { return toNode; }
    public double getWeight() { return weight; }
    public String getEdgeType() { return edgeType; }
}
