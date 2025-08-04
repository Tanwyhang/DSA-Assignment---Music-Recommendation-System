package src;
import java.util.*;

/**
 * BFS State class for traversal
 * Maintains current node, depth, path, and accumulated score during BFS
 */
public class BFSState {
    private final String nodeId;
    private final int depth;
    private final List<String> path;
    private final double accumulatedScore;
    
    public BFSState(String nodeId, int depth, List<String> path, double accumulatedScore) {
        this.nodeId = nodeId;
        this.depth = depth;
        this.path = new ArrayList<>(path);
        this.accumulatedScore = accumulatedScore;
    }
    
    // Getters
    public String getNodeId() { return nodeId; }
    public int getDepth() { return depth; }
    public List<String> getPath() { return path; }
    public double getAccumulatedScore() { return accumulatedScore; }
}
