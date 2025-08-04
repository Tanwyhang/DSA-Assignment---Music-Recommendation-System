package src;
import java.util.*;

/**
 * Node class representing vertices in the graph
 * Supports different node types: USER, SONG, ARTIST, GENRE
 */
public class Node {
    private final String nodeId;
    private final String nodeType; // "USER", "SONG", "ARTIST", "GENRE"
    private final Map<String, String> metadata;
    
    public Node(String nodeId, String nodeType, Map<String, String> metadata) {
        this.nodeId = nodeId;
        this.nodeType = nodeType;
        this.metadata = metadata != null ? metadata : new HashMap<>();
    }
    
    // Getters
    public String getNodeId() { return nodeId; }
    public String getNodeType() { return nodeType; }
    public Map<String, String> getMetadata() { return metadata; }
    
    @Override
    public String toString() {
        return nodeType + ":" + nodeId;
    }
}
