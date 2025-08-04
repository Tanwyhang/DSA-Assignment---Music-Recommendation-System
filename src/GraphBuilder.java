package src;
import java.util.*;

/**
 * GraphBuilder utility class for constructing the music graph
 * Handles creation of nodes and edges from data
 */
public class GraphBuilder {
    
    /**
     * Build graph from nodes and edges data
     * @param nodesData List of node data maps
     * @param edgesData List of edge data maps
     * @return Constructed graph
     */
    public static Graph buildGraph(List<Map<String, String>> nodesData, 
                                 List<Map<String, Object>> edgesData) {
        Graph graph = new Graph();
        
        // Add all nodes to graph
        for (Map<String, String> nodeData : nodesData) {
            String id = nodeData.get("id");
            String type = nodeData.get("type");
            Map<String, String> metadata = new HashMap<>();
            metadata.put("name", nodeData.getOrDefault("name", ""));
            metadata.put("title", nodeData.getOrDefault("title", ""));
            
            Node node = new Node(id, type, metadata);
            graph.addNode(node);
        }
        
        // Add all edges to adjacency list
        for (Map<String, Object> edgeData : edgesData) {
            String fromId = (String) edgeData.get("from");
            String toId = (String) edgeData.get("to");
            double weight = ((Number) edgeData.get("weight")).doubleValue();
            String edgeType = (String) edgeData.get("type");
            
            Edge edge = new Edge(fromId, toId, weight, edgeType);
            graph.addEdge(edge);
        }
        
        return graph;
    }
    
    /**
     * Build graph from Node and Edge objects
     * @param nodes List of Node objects
     * @param edges List of Edge objects
     * @return Constructed graph
     */
    public static Graph buildGraphFromObjects(List<Node> nodes, List<Edge> edges) {
        Graph graph = new Graph();
        
        // Add all nodes to graph
        for (Node node : nodes) {
            graph.addNode(node);
        }
        
        // Add all edges to graph
        for (Edge edge : edges) {
            graph.addEdge(edge);
        }
        
        return graph;
    }
    
    // Helper methods for creating test data
    public static Map<String, String> createNodeData(String id, String type, String name) {
        Map<String, String> nodeData = new HashMap<>();
        nodeData.put("id", id);
        nodeData.put("type", type);
        if (type.equals("SONG")) {
            nodeData.put("title", name);
        } else {
            nodeData.put("name", name);
        }
        return nodeData;
    }
    
    public static Map<String, Object> createEdgeData(String from, String to, 
                                                    double weight, String type) {
        Map<String, Object> edgeData = new HashMap<>();
        edgeData.put("from", from);
        edgeData.put("to", to);
        edgeData.put("weight", weight);
        edgeData.put("type", type);
        return edgeData;
    }
}
