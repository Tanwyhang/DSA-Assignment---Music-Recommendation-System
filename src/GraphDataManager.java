package src;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * GraphDataManager handles file I/O operations for the music recommendation graph
 * Manages loading, saving, and backing up graph data in text format
 */
public class GraphDataManager {
    private static final String DATA_FILE = "src/graph_data.txt";
    private static final String BACKUP_DIR = "src/backups/";
    
    /**
     * Data structure to hold nodes and edges
     */
    public static class GraphData {
        private final List<Node> nodes;
        private final List<Edge> edges;
        
        public GraphData(List<Node> nodes, List<Edge> edges) {
            this.nodes = nodes;
            this.edges = edges;
        }
        
        public List<Node> getNodes() { return nodes; }
        public List<Edge> getEdges() { return edges; }
    }
    
    /**
     * Load graph data from file
     * @return GraphData containing nodes and edges
     */
    public static GraphData loadGraphData() {
        List<Node> nodes = new ArrayList<>();
        List<Edge> edges = new ArrayList<>();
        
        try {
            // Check if file exists
            if (!Files.exists(Paths.get(DATA_FILE))) {
                System.out.println("Data file not found. Creating default data...");
                createDefaultData();
            }
            
            List<String> lines = Files.readAllLines(Paths.get(DATA_FILE));
            boolean readingNodes = false;
            boolean readingEdges = false;
            
            for (String line : lines) {
                line = line.trim();
                
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                
                if (line.equals("[NODES]")) {
                    readingNodes = true;
                    readingEdges = false;
                    continue;
                }
                
                if (line.equals("[EDGES]")) {
                    readingNodes = false;
                    readingEdges = true;
                    continue;
                }
                
                if (readingNodes) {
                    Node node = parseNodeLine(line);
                    if (node != null) {
                        nodes.add(node);
                    }
                }
                
                if (readingEdges) {
                    Edge edge = parseEdgeLine(line);
                    if (edge != null) {
                        edges.add(edge);
                    }
                }
            }
            
            System.out.println("Loaded " + nodes.size() + " nodes and " + edges.size() + " edges from " + DATA_FILE);
            
        } catch (IOException e) {
            System.err.println("Error reading data file: " + e.getMessage());
            return createDefaultGraphData();
        }
        
        return new GraphData(nodes, edges);
    }
    
    /**
     * Save graph data to file
     * @param data GraphData to save
     */
    public static void saveGraphData(GraphData data) {
        try {
            // Ensure directory exists
            Files.createDirectories(Paths.get(DATA_FILE).getParent());
            
            StringBuilder content = new StringBuilder();
            content.append("# Music Recommendation System Graph Data\n");
            content.append("# Generated on: ").append(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)).append("\n\n");
            
            // Write nodes
            content.append("[NODES]\n");
            content.append("# Format: NodeID|NodeType|MetadataKey1:Value1,MetadataKey2:Value2\n");
            for (Node node : data.getNodes()) {
                content.append(formatNodeLine(node)).append("\n");
            }
            
            content.append("\n[EDGES]\n");
            content.append("# Format: FromNodeID|ToNodeID|Weight|EdgeType\n");
            for (Edge edge : data.getEdges()) {
                content.append(formatEdgeLine(edge)).append("\n");
            }
            
            Files.write(Paths.get(DATA_FILE), content.toString().getBytes());
            System.out.println("Graph data saved to " + DATA_FILE);
            
        } catch (IOException e) {
            System.err.println("Error saving data file: " + e.getMessage());
        }
    }
    
    /**
     * Convert a Graph object to GraphData
     * @param graph The graph to convert
     * @return GraphData representation
     */
    public static GraphData convertGraphToData(Graph graph) {
        List<Node> nodes = new ArrayList<>(graph.getNodes().values());
        List<Edge> edges = new ArrayList<>();
        
        // Extract edges from adjacency list
        Set<String> processedEdges = new HashSet<>();
        for (String nodeId : graph.getAdjacencyList().keySet()) {
            List<Neighbor> neighbors = graph.getNeighbors(nodeId);
            for (Neighbor neighbor : neighbors) {
                String edgeKey1 = nodeId + "-" + neighbor.getNodeId();
                String edgeKey2 = neighbor.getNodeId() + "-" + nodeId;
                
                if (!processedEdges.contains(edgeKey1) && !processedEdges.contains(edgeKey2)) {
                    Edge edge = new Edge(nodeId, neighbor.getNodeId(), neighbor.getWeight(), neighbor.getEdgeType());
                    edges.add(edge);
                    processedEdges.add(edgeKey1);
                }
            }
        }
        
        return new GraphData(nodes, edges);
    }
    
    /**
     * Parse a node line from the data file
     * @param line The line to parse
     * @return Node object or null if parsing fails
     */
    private static Node parseNodeLine(String line) {
        try {
            String[] parts = line.split("\\|");
            if (parts.length < 2) return null;
            
            String nodeId = parts[0].trim();
            String nodeType = parts[1].trim();
            Map<String, String> metadata = new HashMap<>();
            
            // Handle legacy format: ID|TYPE|NAME|TITLE or ID|TYPE|NAME|
            if (parts.length >= 3) {
                String thirdField = parts[2].trim();
                if (!thirdField.isEmpty()) {
                    if ("SONG".equals(nodeType)) {
                        metadata.put("title", thirdField);
                    } else {
                        metadata.put("name", thirdField);
                    }
                }
                
                // Handle fourth field for songs (TITLE)
                if (parts.length >= 4 && !parts[3].trim().isEmpty()) {
                    metadata.put("title", parts[3].trim());
                }
            }
            
            // Handle new format with key:value pairs in third field
            if (parts.length > 2 && parts[2].contains(":")) {
                String[] metadataPairs = parts[2].split(",");
                for (String pair : metadataPairs) {
                    String[] keyValue = pair.split(":");
                    if (keyValue.length == 2) {
                        metadata.put(keyValue[0].trim(), keyValue[1].trim());
                    }
                }
            }
            
            return new Node(nodeId, nodeType, metadata);
        } catch (Exception e) {
            System.err.println("Error parsing node line: " + line);
            return null;
        }
    }
    
    /**
     * Parse an edge line from the data file
     * @param line The line to parse
     * @return Edge object or null if parsing fails
     */
    private static Edge parseEdgeLine(String line) {
        try {
            String[] parts = line.split("\\|");
            if (parts.length < 4) return null;
            
            String fromId = parts[0].trim();
            String toId = parts[1].trim();
            double weight = Double.parseDouble(parts[2].trim());
            String edgeType = parts[3].trim();
            
            return new Edge(fromId, toId, weight, edgeType);
        } catch (NumberFormatException e) {
            System.err.println("Error parsing edge line: " + line);
            return null;
        }
    }
    
    /**
     * Format a node for writing to file
     * @param node The node to format
     * @return Formatted string
     */
    private static String formatNodeLine(Node node) {
        StringBuilder sb = new StringBuilder();
        sb.append(node.getNodeId()).append("|").append(node.getNodeType()).append("|");
        
        Map<String, String> metadata = node.getMetadata();
        if ("SONG".equals(node.getNodeType())) {
            // For songs: ID|SONG||TITLE
            String title = metadata.getOrDefault("title", "");
            sb.append("|").append(title);
        } else {
            // For other types: ID|TYPE|NAME|
            String name = metadata.getOrDefault("name", "");
            sb.append(name).append("|");
        }
        
        return sb.toString();
    }
    
    /**
     * Format an edge for writing to file
     * @param edge The edge to format
     * @return Formatted string
     */
    private static String formatEdgeLine(Edge edge) {
        return edge.getFromNode() + "|" + edge.getToNode() + "|" + 
               edge.getWeight() + "|" + edge.getEdgeType();
    }
    
    /**
     * Create default graph data if no file exists
     */
    private static void createDefaultData() {
        GraphData defaultData = createDefaultGraphData();
        saveGraphData(defaultData);
    }
    
    /**
     * Create default graph data structure
     * @return Default GraphData
     */
    private static GraphData createDefaultGraphData() {
        List<Node> nodes = new ArrayList<>();
        List<Edge> edges = new ArrayList<>();
        
        // Create sample users
        nodes.add(new Node("U1", "USER", Map.of("name", "Alice")));
        nodes.add(new Node("U2", "USER", Map.of("name", "Bob")));
        nodes.add(new Node("U3", "USER", Map.of("name", "Charlie")));
        
        // Create sample songs
        nodes.add(new Node("S1", "SONG", Map.of("title", "Song One")));
        nodes.add(new Node("S2", "SONG", Map.of("title", "Song Two")));
        nodes.add(new Node("S3", "SONG", Map.of("title", "Song Three")));
        nodes.add(new Node("S4", "SONG", Map.of("title", "Song Four")));
        
        // Create sample artists
        nodes.add(new Node("A1", "ARTIST", Map.of("name", "Artist Alpha")));
        nodes.add(new Node("A2", "ARTIST", Map.of("name", "Artist Beta")));
        
        // Create sample genres
        nodes.add(new Node("G1", "GENRE", Map.of("name", "Rock")));
        nodes.add(new Node("G2", "GENRE", Map.of("name", "Pop")));
        
        // Create sample edges
        // User listening relationships
        edges.add(new Edge("U1", "S1", 0.9, "LISTENS_TO"));
        edges.add(new Edge("U1", "S2", 0.8, "LISTENS_TO"));
        edges.add(new Edge("U2", "S2", 0.95, "LISTENS_TO"));
        edges.add(new Edge("U2", "S3", 0.7, "LISTENS_TO"));
        edges.add(new Edge("U3", "S1", 0.85, "LISTENS_TO"));
        
        // Song-Artist relationships
        edges.add(new Edge("S1", "A1", 1.0, "CREATED_BY"));
        edges.add(new Edge("S2", "A1", 1.0, "CREATED_BY"));
        edges.add(new Edge("S3", "A2", 1.0, "CREATED_BY"));
        edges.add(new Edge("S4", "A2", 1.0, "CREATED_BY"));
        
        // Song-Genre relationships
        edges.add(new Edge("S1", "G1", 1.0, "BELONGS_TO"));
        edges.add(new Edge("S2", "G2", 1.0, "BELONGS_TO"));
        edges.add(new Edge("S3", "G1", 1.0, "BELONGS_TO"));
        edges.add(new Edge("S4", "G2", 1.0, "BELONGS_TO"));
        
        // Artist similarity
        edges.add(new Edge("A1", "A2", 0.6, "SIMILAR_TO"));
        
        return new GraphData(nodes, edges);
    }
    
    /**
     * Create a backup of the current data file
     */
    public static void backupData() {
        try {
            if (!Files.exists(Paths.get(DATA_FILE))) {
                System.out.println("No data file to backup.");
                return;
            }
            
            // Create backup directory if it doesn't exist
            Files.createDirectories(Paths.get(BACKUP_DIR));
            
            // Create backup filename with timestamp
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String backupFile = BACKUP_DIR + "graph_data_backup_" + timestamp + ".txt";
            
            Files.copy(Paths.get(DATA_FILE), Paths.get(backupFile));
            System.out.println("Data backed up to: " + backupFile);
            
        } catch (IOException e) {
            System.err.println("Error creating backup: " + e.getMessage());
        }
    }
}
