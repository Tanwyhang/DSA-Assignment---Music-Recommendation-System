package src;
import java.util.*;

/**
 * GraphRenderer class for visualizing the graph structure
 * Provides ASCII-based graph rendering and traversal path visualization
 */
public class GraphRenderer {
    
    /**
     * Render the entire graph structure
     * @param graph The graph to render
     * @return String representation of the graph
     */
    public static String renderGraph(Graph graph) {
        StringBuilder result = new StringBuilder();
        result.append("HIERARCHICAL GRAPH VISUALIZATION\n");
        result.append("================================\n\n");
        
        // Render hierarchical structure
        result.append(renderHierarchicalStructure(graph));
        
        // Display detailed connections
        result.append("\nDETAILED CONNECTIONS:\n");
        result.append("====================\n");
        result.append(renderConnections(graph));
        
        return result.toString();
    }
    
    /**
     * Render hierarchical structure showing relationships
     * @param graph The graph to render
     * @return String representation of hierarchical structure
     */
    private static String renderHierarchicalStructure(Graph graph) {
        StringBuilder result = new StringBuilder();
        Map<String, List<Node>> nodesByType = groupNodesByType(graph);
        
        // Start with users at the top level
        if (nodesByType.containsKey("USER")) {
            result.append("USERS:\n");
            result.append("======\n");
            
            for (Node user : nodesByType.get("USER")) {
                result.append(renderUserHierarchy(user, graph, 0));
                result.append("\n");
            }
        }
        
        // Show orphaned nodes (nodes not connected to any user)
        result.append(renderOrphanedNodes(graph, nodesByType));
        
        return result.toString();
    }
    
    /**
     * Render hierarchy for a specific user showing their connections
     */
    private static String renderUserHierarchy(Node user, Graph graph, int depth) {
        StringBuilder result = new StringBuilder();
        String indent = "  ".repeat(depth);
        String userName = getNodeDisplayName(user);
        
        // User node
        result.append(indent).append("U ").append(user.getNodeId())
              .append(" (").append(userName).append(")\n");
        
        // Get user's direct connections grouped by type
        Map<String, List<Node>> connectionsByType = getUserConnectionsByType(user, graph);
        
        // Show songs the user listens to
        if (connectionsByType.containsKey("SONG")) {
            result.append(indent).append("+- LISTENS TO:\n");
            List<Node> songs = connectionsByType.get("SONG");
            for (int i = 0; i < songs.size(); i++) {
                Node song = songs.get(i);
                boolean isLast = (i == songs.size() - 1);
                String songPrefix = isLast ? "\\-" : "+-";
                result.append(indent).append("|  ").append(songPrefix).append(" S ")
                      .append(song.getNodeId()).append(" (").append(getNodeDisplayName(song)).append(")\n");
                
                // Show song's artists and genres
                result.append(renderSongDetails(song, graph, indent + "|     ", isLast));
            }
        }
        
        // Show artists the user might be connected to directly
        if (connectionsByType.containsKey("ARTIST")) {
            result.append(indent).append("+- FOLLOWS ARTISTS:\n");
            List<Node> artists = connectionsByType.get("ARTIST");
            for (int i = 0; i < artists.size(); i++) {
                Node artist = artists.get(i);
                boolean isLast = (i == artists.size() - 1);
                String artistPrefix = isLast ? "\\-" : "+-";
                result.append(indent).append("|  ").append(artistPrefix).append(" A ")
                      .append(artist.getNodeId()).append(" (").append(getNodeDisplayName(artist)).append(")\n");
            }
        }
        
        // Show genres the user might be connected to directly
        if (connectionsByType.containsKey("GENRE")) {
            result.append(indent).append("\\- LIKES GENRES:\n");
            List<Node> genres = connectionsByType.get("GENRE");
            for (int i = 0; i < genres.size(); i++) {
                Node genre = genres.get(i);
                boolean isLast = (i == genres.size() - 1);
                String genrePrefix = isLast ? "\\-" : "+-";
                result.append(indent).append("   ").append(genrePrefix).append(" G ")
                      .append(genre.getNodeId()).append(" (").append(getNodeDisplayName(genre)).append(")\n");
            }
        }
        
        return result.toString();
    }
    
    /**
     * Get user's connections grouped by node type
     */
    private static Map<String, List<Node>> getUserConnectionsByType(Node user, Graph graph) {
        Map<String, List<Node>> connectionsByType = new HashMap<>();
        List<Neighbor> neighbors = graph.getNeighbors(user.getNodeId());
        
        for (Neighbor neighbor : neighbors) {
            Node connectedNode = graph.getNode(neighbor.getNodeId());
            String nodeType = connectedNode.getNodeType();
            connectionsByType.computeIfAbsent(nodeType, _ -> new ArrayList<>()).add(connectedNode);
        }
        
        return connectionsByType;
    }
    
    /**
     * Render detailed information for a song (its artists and genres)
     */
    private static String renderSongDetails(Node song, Graph graph, String baseIndent, boolean isLastSong) {
        StringBuilder result = new StringBuilder();
        List<Neighbor> songNeighbors = graph.getNeighbors(song.getNodeId());
        
        List<Node> artists = new ArrayList<>();
        List<Node> genres = new ArrayList<>();
        
        // Categorize song's connections
        for (Neighbor neighbor : songNeighbors) {
            Node connectedNode = graph.getNode(neighbor.getNodeId());
            if ("ARTIST".equals(connectedNode.getNodeType())) {
                artists.add(connectedNode);
            } else if ("GENRE".equals(connectedNode.getNodeType())) {
                genres.add(connectedNode);
            }
        }
        
        String continuationChar = isLastSong ? " " : "|";
        
        // Show artists
        if (!artists.isEmpty()) {
            for (int i = 0; i < artists.size(); i++) {
                Node artist = artists.get(i);
                boolean isLastArtist = (i == artists.size() - 1) && genres.isEmpty();
                String artistPrefix = isLastArtist ? "\\-" : "+-";
                result.append(baseIndent).append(continuationChar).append(artistPrefix).append(" by A ")
                      .append(artist.getNodeId()).append(" (").append(getNodeDisplayName(artist)).append(")\n");
            }
        }
        
        // Show genres
        if (!genres.isEmpty()) {
            for (int i = 0; i < genres.size(); i++) {
                Node genre = genres.get(i);
                boolean isLastGenre = (i == genres.size() - 1);
                String genrePrefix = isLastGenre ? "\\-" : "+-";
                result.append(baseIndent).append(continuationChar).append(genrePrefix).append(" in G ")
                      .append(genre.getNodeId()).append(" (").append(getNodeDisplayName(genre)).append(")\n");
            }
        }
        
        return result.toString();
    }
    
    /**
     * Render nodes that are not connected to any user
     */
    private static String renderOrphanedNodes(Graph graph, Map<String, List<Node>> nodesByType) {
        StringBuilder result = new StringBuilder();
        Set<String> connectedNodes = new HashSet<>();
        
        // Find all nodes connected to users
        if (nodesByType.containsKey("USER")) {
            for (Node user : nodesByType.get("USER")) {
                List<Neighbor> neighbors = graph.getNeighbors(user.getNodeId());
                for (Neighbor neighbor : neighbors) {
                    connectedNodes.add(neighbor.getNodeId());
                    // Also add nodes connected to those nodes (2 degrees)
                    List<Neighbor> secondDegree = graph.getNeighbors(neighbor.getNodeId());
                    for (Neighbor second : secondDegree) {
                        connectedNodes.add(second.getNodeId());
                    }
                }
            }
        }
        
        // Find orphaned nodes
        List<Node> orphanedNodes = new ArrayList<>();
        for (String type : Arrays.asList("SONG", "ARTIST", "GENRE")) {
            if (nodesByType.containsKey(type)) {
                for (Node node : nodesByType.get(type)) {
                    if (!connectedNodes.contains(node.getNodeId())) {
                        orphanedNodes.add(node);
                    }
                }
            }
        }
        
        if (!orphanedNodes.isEmpty()) {
            result.append("\nORPHANED NODES (not connected to any user):\n");
            result.append("==========================================\n");
            for (Node node : orphanedNodes) {
                String symbol = getTypeSymbol(node.getNodeType());
                result.append("\\- ").append(symbol).append(" ").append(node.getNodeId())
                      .append(" (").append(getNodeDisplayName(node)).append(")\n");
            }
        }
        
        return result.toString();
    }
    
    /**
     * Group nodes by their type
     */
    private static Map<String, List<Node>> groupNodesByType(Graph graph) {
        Map<String, List<Node>> nodesByType = new HashMap<>();
        
        for (Node node : graph.getNodes().values()) {
            String type = node.getNodeType();
            nodesByType.computeIfAbsent(type, _ -> new ArrayList<>()).add(node);
        }
        
        return nodesByType;
    }
    
    /**
     * Render connections between nodes
     */
    private static String renderConnections(Graph graph) {
        StringBuilder result = new StringBuilder();
        Set<String> processedEdges = new HashSet<>();
        
        for (String nodeId : graph.getAdjacencyList().keySet()) {
            Node node = graph.getNode(nodeId);
            List<Neighbor> neighbors = graph.getNeighbors(nodeId);
            
            for (Neighbor neighbor : neighbors) {
                String edgeKey1 = nodeId + "-" + neighbor.getNodeId();
                String edgeKey2 = neighbor.getNodeId() + "-" + nodeId;
                
                if (!processedEdges.contains(edgeKey1) && !processedEdges.contains(edgeKey2)) {
                    Node neighborNode = graph.getNode(neighbor.getNodeId());
                    String connection = formatConnection(node, neighborNode, neighbor);
                    result.append(connection).append("\n");
                    processedEdges.add(edgeKey1);
                }
            }
        }
        
        return result.toString();
    }
    
    /**
     * Format a connection between two nodes
     */
    private static String formatConnection(Node from, Node to, Neighbor neighbor) {
        String fromStr = getTypeSymbol(from.getNodeType()) + " " + from.getNodeId();
        String toStr = getTypeSymbol(to.getNodeType()) + " " + to.getNodeId();
        String edgeInfo = String.format("%.2f (%s)", neighbor.getWeight(), neighbor.getEdgeType());
        
        return String.format("%-15s <==[%s]==> %-15s", fromStr, edgeInfo, toStr);
    }
    
    /**
     * Get display symbol for node type
     */
    private static String getTypeSymbol(String nodeType) {
        return switch (nodeType) {
            case "USER" -> "U";
            case "SONG" -> "S";
            case "ARTIST" -> "A";
            case "GENRE" -> "G";
            default -> "-";
        };
    }
    
    /**
     * Get display name for a node
     */
    public static String getNodeDisplayName(Node node) {
        Map<String, String> metadata = node.getMetadata();
        if (metadata.containsKey("title") && !metadata.get("title").isEmpty()) {
            return metadata.get("title");
        }
        if (metadata.containsKey("name") && !metadata.get("name").isEmpty()) {
            return metadata.get("name");
        }
        return node.getNodeId();
    }
    
    /**
     * Render a specific traversal path
     * @param path The traversal path to render
     * @param graph The graph containing the nodes
     * @return String representation of the path
     */
    public static String renderPath(List<String> path, Graph graph) {
        StringBuilder result = new StringBuilder();
        result.append("TRAVERSAL PATH VISUALIZATION\n");
        result.append("===========================\n\n");
        
        for (int i = 0; i < path.size(); i++) {
            String nodeId = path.get(i);
            Node node = graph.getNode(nodeId);
            
            // Add indentation based on depth
            String indent = "  ".repeat(i);
            
            // Node representation
            result.append(indent).append(formatNodeForPath(node, i));
            
            // Add arrow for next connection
            if (i < path.size() - 1) {
                result.append("\n").append(indent).append("  |\n").append(indent).append("  v\n");
            }
        }
        
        return result.toString();
    }
    
    /**
     * Render recommendation paths
     * @param recommendations List of recommendations with paths
     * @param graph The graph containing the nodes
     * @return String representation of recommendation paths
     */
    public static String renderRecommendationPaths(List<Recommendation> recommendations, Graph graph) {
        StringBuilder result = new StringBuilder();
        result.append("RECOMMENDATION PATHS VISUALIZATION\n");
        result.append("==================================\n\n");
        
        for (int i = 0; i < Math.min(recommendations.size(), 5); i++) {
            Recommendation rec = recommendations.get(i);
            result.append("Path ").append(i + 1).append(" (Score: ").append(String.format("%.4f", rec.getScore())).append("):\n");
            result.append(renderPath(rec.getPath(), graph));
            result.append("\n").append("-".repeat(50)).append("\n\n");
        }
        
        return result.toString();
    }
    
    /**
     * Format a node for path display
     */
    private static String formatNodeForPath(Node node, int depth) {
        String symbol = getTypeSymbol(node.getNodeType());
        String name = getNodeDisplayName(node);
        String depthInfo = depth == 0 ? " (START)" : " (Depth " + depth + ")";
        
        return symbol + " " + node.getNodeId() + " (" + name + ")" + depthInfo;
    }
    
    /**
     * Render graph statistics
     * @param graph The graph to analyze
     * @return String representation of graph statistics
     */
    public static String renderGraphStats(Graph graph) {
        StringBuilder result = new StringBuilder();
        result.append("GRAPH STATISTICS\n");
        result.append("================\n");
        
        // Count nodes by type
        Map<String, Integer> nodeTypeCounts = new HashMap<>();
        for (Node node : graph.getNodes().values()) {
            nodeTypeCounts.merge(node.getNodeType(), 1, Integer::sum);
        }
        
        result.append("Node counts:\n");
        for (Map.Entry<String, Integer> entry : nodeTypeCounts.entrySet()) {
            result.append("  ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }
        
        // Count edges by type
        Map<String, Integer> edgeTypeCounts = new HashMap<>();
        Set<String> processedEdges = new HashSet<>();
        
        for (String nodeId : graph.getAdjacencyList().keySet()) {
            for (Neighbor neighbor : graph.getNeighbors(nodeId)) {
                String edgeKey1 = nodeId + "-" + neighbor.getNodeId();
                String edgeKey2 = neighbor.getNodeId() + "-" + nodeId;
                
                if (!processedEdges.contains(edgeKey1) && !processedEdges.contains(edgeKey2)) {
                    edgeTypeCounts.merge(neighbor.getEdgeType(), 1, Integer::sum);
                    processedEdges.add(edgeKey1);
                }
            }
        }
        
        result.append("\nEdge counts:\n");
        for (Map.Entry<String, Integer> entry : edgeTypeCounts.entrySet()) {
            result.append("  ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }
        
        result.append("\nTotal nodes: ").append(graph.getNodes().size()).append("\n");
        result.append("Total edges: ").append(processedEdges.size()).append("\n");
        
        return result.toString();
    }
    
    /**
     * Launch GUI visualization of the graph
     * @param graph The graph to visualize
     * @param recommendations Optional recommendations to highlight
     * @param targetUser Optional target user for context
     */
    public static void showGraphGUI(Graph graph, List<Recommendation> recommendations, String targetUser) {
        GraphVisualizerSwing.showGraph(graph, recommendations, targetUser);
    }
    
    /**
     * Launch GUI visualization of the graph (without recommendations)
     * @param graph The graph to visualize
     */
    public static void showGraphGUI(Graph graph) {
        GraphVisualizerSwing.showGraph(graph);
    }
}
