package src;
import java.util.*;

/**
 * Graph-Based Music Recommendation System using BFS
 * Interactive CLI application with CRUD operations and visualization
 * Author: GitHub Copilot
 * Date: August 3, 2025
 */
public class Main {
    // ANSI Color codes
    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";
    private static final String CYAN = "\u001B[36m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String BLUE = "\u001B[34m";
    private static final String RED = "\u001B[31m";
    
    private Graph graph;
    private final Scanner scanner;
    private boolean running;
    
    /**
     * Main method to start the interactive CLI application
     */
    public static void main(String[] args) {
        // Show welcome message and menu
        showWelcomeMenu();
        
        // Start interactive CLI
        Main cli = new Main();
        cli.start();
    }
    
    /**
     * Display welcome message and available options
     */
    private static void showWelcomeMenu() {
        StringBuilder welcome = new StringBuilder();
        
        welcome.append(BOLD).append(CYAN).append("MUSIC RECOMMENDATION SYSTEM").append(RESET).append("\n")
               .append(YELLOW).append("Graph-Based BFS Algorithm").append(RESET).append("\n\n")
               .append("Welcome! This system uses BFS traversal to recommend songs\n")
               .append("based on user preferences and graph relationships.\n\n")
               .append(BOLD).append("Features:").append(RESET).append("\n")
               .append("- Generate ").append(GREEN).append("music recommendations").append(RESET).append("\n")
               .append("- Manage ").append(BLUE).append("graph data").append(RESET).append(" (nodes & edges)\n")
               .append("- Visualize ").append(CYAN).append("connections").append(RESET).append(" and paths\n\n")
               .append("Starting interactive mode...");
        
        System.out.println(StringUtils.beautify(welcome.toString(), StringUtils.BorderColor.BLUE));
        System.out.println();
    }
    
    /**
     * Run a quick demonstration of the system
     */
    private void runDemo() {
        String demoHeader = BOLD + CYAN + "DEMO MODE" + RESET;
        System.out.println(StringUtils.beautify(demoHeader, StringUtils.BorderColor.BLUE));
        System.out.println();
        
        // Use the current graph instance instead of loading new data
        System.out.println(GraphRenderer.renderGraph(graph));
        
        // Generate recommendations for U1
        String targetUser = "U1";
        
        // Check if U1 exists in the current graph
        if (!graph.getNodes().containsKey(targetUser)) {
            // Find the first available user
            for (Node node : graph.getNodes().values()) {
                if ("USER".equals(node.getNodeType())) {
                    targetUser = node.getNodeId();
                    break;
                }
            }
        }
        
        if (!graph.getNodes().containsKey(targetUser)) {
            System.out.println(StringUtils.beautify("No users found in the graph for demo!", StringUtils.BorderColor.RED));
            return;
        }
        
        Set<String> userHistory = RecommendationEngine.filterUserHistory(targetUser, graph);
        List<Recommendation> recommendations = RecommendationEngine.generateRecommendations(
            targetUser, 3, graph, userHistory);
        
        System.out.println("User History for " + targetUser + ": " + userHistory);
        System.out.println();
        System.out.println(OutputFormatter.formatOutput(recommendations));
        
        // Show recommendation paths
        if (!recommendations.isEmpty()) {
            System.out.println(GraphRenderer.renderRecommendationPaths(recommendations, graph));
        }
        
        // Show statistics
        System.out.println(GraphRenderer.renderGraphStats(graph));
        
        String completion = BOLD + GREEN + "Demo completed!" + RESET + 
                           " Explore more features from the main menu.";
        System.out.println(StringUtils.beautify(completion, StringUtils.BorderColor.BLUE));
    }
    
    public Main() {
        this.scanner = new Scanner(System.in);
        this.running = true;
        loadGraph();
    }
    
    /**
     * Start the CLI application
     */
    public void start() {
        try (scanner) {
            printWelcome();
            
            while (running) {
                printMenu();
                String choice = scanner.nextLine().trim();
                handleChoice(choice);
            }
        }
    }
    
    /**
     * Load graph from file
     */
    private void loadGraph() {
        try {
            GraphDataManager.GraphData data = GraphDataManager.loadGraphData();
            this.graph = GraphBuilder.buildGraphFromObjects(data.getNodes(), data.getEdges());
            System.out.println(GREEN + "Graph loaded successfully!" + RESET);
        } catch (Exception e) {
            System.err.println("Error loading graph: " + e.getMessage());
            System.exit(1);
        }
    }
    
    /**
     * Save graph to file
     */
    private void saveGraph() {
        try {
            GraphDataManager.GraphData data = GraphDataManager.convertGraphToData(graph);
            GraphDataManager.saveGraphData(data);
        } catch (Exception e) {
            System.err.println("Error saving graph: " + e.getMessage());
        }
    }
    
    /**
     * Print welcome message
     */
    private void printWelcome() {
        StringBuilder welcome = new StringBuilder();
        
        welcome.append(BOLD).append("System Ready!").append(RESET).append("\n")
               .append("Graph data loaded successfully.");
        
        System.out.println(StringUtils.beautify(welcome.toString()));
        System.out.println();
    }
    
    /**
     * Print main menu
     */
    private void printMenu() {
        StringBuilder menu = new StringBuilder();
        
        menu.append(BOLD).append(CYAN).append("MUSIC RECOMMENDATION SYSTEM").append(RESET).append("\n\n")
            .append(BOLD).append("MAIN MENU").append(RESET).append("\n\n")
            .append(BOLD).append("1.").append(RESET).append(" ").append(GREEN).append("Generate Recommendations & Visualize").append(RESET).append("\n")
            .append(BOLD).append("2.").append(RESET).append(" ").append(BLUE).append("Manage Nodes").append(RESET).append(" (Add/Update/Remove/List/Search)\n")
            .append(BOLD).append("3.").append(RESET).append(" ").append(YELLOW).append("Manage Edges").append(RESET).append(" (Add/Update/Remove/List)\n")
            .append(BOLD).append("4.").append(RESET).append(" ").append(CYAN).append("Show User History").append(RESET).append("\n")
            .append(BOLD).append("5.").append(RESET).append(" ").append(YELLOW).append("Backup Data").append(RESET).append("\n")
            .append(BOLD).append("6.").append(RESET).append(" ").append(CYAN).append("Run Demo").append(RESET).append("\n")
            .append(BOLD).append("7.").append(RESET).append(" ").append(GREEN).append("Save & Exit").append(RESET).append("\n\n")
            .append(BOLD).append("Enter your choice (1-7): ").append(RESET);
        
        System.out.println(StringUtils.beautify(menu.toString()));
        System.out.print(BOLD + "> " + RESET);
    }
    
    /**
     * Handle user choice
     */
    private void handleChoice(String choice) {
        try {
            switch (choice) {
                case "1" -> handleRecommendationsAndVisualization();
                case "2" -> handleNodeManagement();
                case "3" -> handleEdgeManagement();
                case "4" -> showUserHistory();
                case "5" -> backupData();
                case "6" -> runDemo();
                case "7" -> exitApplication();
                default -> System.out.println("Invalid choice! Please enter a number between 1-7.");
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
        
        if (!choice.equals("7")) {
            waitForEnter();
        }
    }
    
    /**
     * Handle recommendations and visualization (executes all visualization components)
     */
    private void handleRecommendationsAndVisualization() {
        StringBuilder header = new StringBuilder();
        header.append(BOLD).append(CYAN).append("COMPREHENSIVE RECOMMENDATIONS & VISUALIZATION").append(RESET).append("\n")
               .append("Generating complete analysis including recommendations, graph visualization, and statistics...");
        
        System.out.println(StringUtils.beautify(header.toString(), StringUtils.BorderColor.BLUE));
        System.out.println();
        
        // Step 1: Get user input for recommendations
        String userId = getUserForRecommendations();
        if (userId == null) return; // User cancelled or no users available
        
        // Step 2: Generate recommendations
        System.out.println(StringUtils.beautify("STEP 1: GENERATING MUSIC RECOMMENDATIONS", StringUtils.BorderColor.BLUE));
        List<Recommendation> recommendations = generateRecommendationsForUser(userId);
        
        // Step 3: Show graph visualization (text)
        System.out.println(StringUtils.beautify("STEP 2: GRAPH VISUALIZATION (TEXT)", StringUtils.BorderColor.BLUE));
        showGraphVisualization();
        
        // Step 4: Show graph statistics
        System.out.println(StringUtils.beautify("STEP 3: GRAPH STATISTICS", StringUtils.BorderColor.BLUE));
        showGraphStatistics();
        
        // Step 5: Show recommendation paths if available
        if (!recommendations.isEmpty()) {
            System.out.println(StringUtils.beautify("STEP 4: RECOMMENDATION PATHS", StringUtils.BorderColor.BLUE));
            System.out.println(GraphRenderer.renderRecommendationPaths(recommendations, graph));
        }
        
        // Step 6: Offer GUI visualization
        System.out.println(StringUtils.beautify("STEP 5: GUI VISUALIZATION", StringUtils.BorderColor.BLUE));
        System.out.print("Launching GUI visualization with highlighted recommendation paths...\n");
        showGraphGUI();
        if (!recommendations.isEmpty()) {
            // Show GUI with recommendations highlighted
            GraphRenderer.showGraphGUI(graph, recommendations, userId);
        }
        
        // Summary
        StringBuilder summary = new StringBuilder();
        summary.append(BOLD).append(GREEN).append("ANALYSIS COMPLETE!").append(RESET).append("\n\n")
               .append("Generated ").append(YELLOW).append(recommendations.size()).append(RESET).append(" recommendations for user ").append(CYAN).append(userId).append(RESET).append("\n")
               .append("Displayed complete graph visualization and statistics\n")
               .append("Launched interactive GUI for detailed exploration");
        
        System.out.println(StringUtils.beautify(summary.toString(), StringUtils.BorderColor.BLUE));
    }
    
    /**
     * Handle node management operations
     */
    private void handleNodeManagement() {
        StringBuilder submenu = new StringBuilder();
        submenu.append(BOLD).append("NODE MANAGEMENT").append(RESET).append("\n\n")
               .append(BOLD).append("1.").append(RESET).append(" List All Nodes\n")
               .append(BOLD).append("2.").append(RESET).append(" Search Nodes\n")
               .append(BOLD).append("3.").append(RESET).append(" Add Node\n")
               .append(BOLD).append("4.").append(RESET).append(" Update Node\n")
               .append(BOLD).append("5.").append(RESET).append(" ").append(RED).append("Remove Node").append(RESET).append("\n")
               .append(BOLD).append("6.").append(RESET).append(" ").append(CYAN).append("Quick Recommendations").append(RESET).append("\n")
               .append(BOLD).append("7.").append(RESET).append(" Back to Main Menu\n\n")
               .append(BOLD).append("Enter your choice (1-7): ").append(RESET);
        
        System.out.println(StringUtils.beautify(submenu.toString()));
        System.out.print(BOLD + "> " + RESET);
        String choice = scanner.nextLine().trim();
        
        switch (choice) {
            case "1" -> listAllNodes();
            case "2" -> searchNodes();
            case "3" -> addNode();
            case "4" -> updateNode();
            case "5" -> removeNode();
            case "6" -> generateRecommendations();
            case "7" -> { /* Return to main menu */ }
            default -> System.out.println("Invalid choice! Please enter a number between 1-7.");
        }
    }
    
    /**
     * Handle edge management operations
     */
    private void handleEdgeManagement() {
        StringBuilder submenu = new StringBuilder();
        submenu.append(BOLD).append("EDGE MANAGEMENT").append(RESET).append("\n\n")
               .append(BOLD).append("1.").append(RESET).append(" List All Edges\n")
               .append(BOLD).append("2.").append(RESET).append(" Add Edge\n")
               .append(BOLD).append("3.").append(RESET).append(" Update Edge\n")
               .append(BOLD).append("4.").append(RESET).append(" ").append(RED).append("Remove Edge").append(RESET).append("\n")
               .append(BOLD).append("5.").append(RESET).append(" Back to Main Menu\n\n")
               .append(BOLD).append("Enter your choice (1-5): ").append(RESET);
        
        System.out.println(StringUtils.beautify(submenu.toString()));
        System.out.print(BOLD + "> " + RESET);
        String choice = scanner.nextLine().trim();
        
        switch (choice) {
            case "1" -> listAllEdges();
            case "2" -> addEdge();
            case "3" -> updateEdge();
            case "4" -> removeEdge();
            case "5" -> { /* Return to main menu */ }
            default -> System.out.println("Invalid choice! Please enter a number between 1-5.");
        }
    }

    /**
     * Show graph visualization (text-based)
     */
    private void showGraphVisualization() {
        System.out.println("\n" + GraphRenderer.renderGraph(graph));
    }    /**
     * Show graph visualization (GUI-based)
     */
    private void showGraphGUI() {
        System.out.println("Launching GUI visualization...");
        GraphRenderer.showGraphGUI(graph);
    }
    
    /**
     * Show graph statistics
     */
    private void showGraphStatistics() {
        System.out.println("\n" + GraphRenderer.renderGraphStats(graph));
    }
    
    /**
     * Generate recommendations for a user
     */
    private void generateRecommendations() {
        // Display available users
        StringBuilder userList = new StringBuilder();
        userList.append(BOLD).append("Available Users:").append(RESET).append("\n\n");
        
        boolean hasUsers = false;
        for (Node node : graph.getNodes().values()) {
            if ("USER".equals(node.getNodeType())) {
                hasUsers = true;
                String displayName = GraphRenderer.getNodeDisplayName(node);
                userList.append("- ").append(GREEN).append(node.getNodeId()).append(RESET)
                       .append(" - ").append(displayName).append("\n");
            }
        }
        
        if (!hasUsers) {
            System.out.println(StringUtils.beautify("No users found in the system!", StringUtils.BorderColor.RED));
            return;
        }
        
        System.out.println(StringUtils.beautify(userList.toString()));
        System.out.print(BOLD + "Enter user ID for recommendations: " + RESET);
        String userId = scanner.nextLine().trim();
        
        if (!graph.getNodes().containsKey(userId)) {
            System.out.println(StringUtils.beautify("Error: User ID '" + userId + "' not found!", StringUtils.BorderColor.RED));
            return;
        }
        
        Node userNode = graph.getNode(userId);
        if (!"USER".equals(userNode.getNodeType())) {
            System.out.println(StringUtils.beautify("Error: '" + userId + "' is not a user node!", StringUtils.BorderColor.RED));
            return;
        }
        
        System.out.print(BOLD + "Enter maximum depth (default 3): " + RESET);
        String depthStr = scanner.nextLine().trim();
        int maxDepth = depthStr.isEmpty() ? 3 : Integer.parseInt(depthStr);
        
        // Generate recommendations
        Set<String> userHistory = RecommendationEngine.filterUserHistory(userId, graph);
        List<Recommendation> recommendations = RecommendationEngine.generateRecommendations(
            userId, maxDepth, graph, userHistory);
        
        // Display beautified recommendation summary
        System.out.println("\n" + OutputFormatter.generateRecommendationSummary(userId, recommendations, graph));
        
        // Show detailed results directly
        System.out.println("\nUser History: " + userHistory);
        System.out.println("\n" + OutputFormatter.formatOutput(recommendations));
        
        // Show path visualization
        if (!recommendations.isEmpty()) {
            System.out.println("\n" + GraphRenderer.renderRecommendationPaths(recommendations, graph));
            
            // Offer GUI visualization
            System.out.print("\nWould you like to see the graph visualization with highlighted paths? (y/n): ");
            String response = scanner.nextLine().trim().toLowerCase();
            if (response.equals("y") || response.equals("yes")) {
                System.out.println("Launching GUI with highlighted recommendation paths...");
                GraphRenderer.showGraphGUI(graph, recommendations, userId);
            }
        }
    }
    
    /**
     * Add a new node
     */
    private void addNode() {
        // Display node type choices
        StringBuilder typeMenu = new StringBuilder();
        typeMenu.append(BOLD).append("Select Node Type:").append(RESET).append("\n\n")
                .append(BOLD).append("1.").append(RESET).append(" ").append(GREEN).append("USER").append(RESET).append(" - Music listener\n")
                .append(BOLD).append("2.").append(RESET).append(" ").append(BLUE).append("SONG").append(RESET).append(" - Music track\n")
                .append(BOLD).append("3.").append(RESET).append(" ").append(YELLOW).append("ARTIST").append(RESET).append(" - Musician/Band\n")
                .append(BOLD).append("4.").append(RESET).append(" ").append(CYAN).append("GENRE").append(RESET).append(" - Music category\n\n")
                .append(BOLD).append("Enter your choice (1-4): ").append(RESET);
        
        System.out.println(StringUtils.beautify(typeMenu.toString()));
        System.out.print(BOLD + "> " + RESET);
        String choice = scanner.nextLine().trim();
        
        String nodeType;
        switch (choice) {
            case "1" -> nodeType = "USER";
            case "2" -> nodeType = "SONG";
            case "3" -> nodeType = "ARTIST";
            case "4" -> nodeType = "GENRE";
            default -> {
                System.out.println(StringUtils.beautify("Error: Invalid choice! Please enter a number between 1-4.", StringUtils.BorderColor.RED));
                return;
            }
        }
        
        System.out.print("Enter name/title: ");
        String name = scanner.nextLine().trim();
        
        if (name.trim().isEmpty()) {
            System.out.println(StringUtils.beautify("Error: Name/title cannot be empty!", StringUtils.BorderColor.RED));
            return;
        }
        
        // Generate unique node ID
        String nodeId = generateNodeId(nodeType);
        
        // Create node
        Map<String, String> metadata = new HashMap<>();
        if ("SONG".equals(nodeType)) {
            metadata.put("title", name);
        } else {
            metadata.put("name", name);
        }
        
        Node newNode = new Node(nodeId, nodeType, metadata);
        graph.addNode(newNode);
        
        String successMessage = GREEN + "Success!" + RESET + "\nNode '" + nodeId + "' (" + name + ") added successfully!";
        System.out.println(StringUtils.beautify(successMessage, StringUtils.BorderColor.BLUE));
        saveGraph();
    }
    
    /**
     * Generate a unique node ID based on node type
     * @param nodeType The type of node (USER, SONG, ARTIST, GENRE)
     * @return A unique node ID
     */
    private String generateNodeId(String nodeType) {
        String prefix;
        switch (nodeType) {
            case "USER" -> prefix = "U";
            case "SONG" -> prefix = "S";
            case "ARTIST" -> prefix = "A";
            case "GENRE" -> prefix = "G";
            default -> prefix = "N";
        }
        
        int counter = 1;
        String nodeId;
        
        // Find the next available ID
        do {
            nodeId = prefix + counter;
            counter++;
        } while (graph.getNodes().containsKey(nodeId));
        
        return nodeId;
    }
    
    /**
     * Remove a node
     */
    private void removeNode() {
        displayAvailableNodes(null, "Available Nodes:");
        
        System.out.print(BOLD + "Enter node ID to remove: " + RESET);
        String nodeId = scanner.nextLine().trim();
        
        if (!graph.getNodes().containsKey(nodeId)) {
            System.out.println(StringUtils.beautify("Error: Node with ID '" + nodeId + "' not found!", StringUtils.BorderColor.RED));
            return;
        }
        
        // Remove all edges connected to this node
        for (String otherNodeId : graph.getAdjacencyList().keySet()) {
            List<Neighbor> neighbors = graph.getNeighbors(otherNodeId);
            neighbors.removeIf(neighbor -> neighbor.getNodeId().equals(nodeId));
        }
        
        // Remove the node itself
        graph.getNodes().remove(nodeId);
        graph.getAdjacencyList().remove(nodeId);
        
        System.out.println("Node '" + nodeId + "' and all its connections removed successfully!");
        saveGraph();
    }
    
    /**
     * Update a node
     */
    private void updateNode() {
        displayAvailableNodes(null, "Available Nodes:");
        
        System.out.print(BOLD + "Enter node ID to update: " + RESET);
        String nodeId = scanner.nextLine().trim();
        
        if (!graph.getNodes().containsKey(nodeId)) {
            System.out.println(StringUtils.beautify("Error: Node with ID '" + nodeId + "' not found!", StringUtils.BorderColor.RED));
            return;
        }
        
        Node currentNode = graph.getNode(nodeId);
        System.out.println("Current node: " + currentNode.getNodeType() + " - " + 
                         GraphRenderer.getNodeDisplayName(currentNode));
        
        System.out.print("Enter new name/title (press Enter to keep current): ");
        String newName = scanner.nextLine().trim();
        
        if (!newName.isEmpty()) {
            Map<String, String> metadata = new HashMap<>(currentNode.getMetadata());
            if ("SONG".equals(currentNode.getNodeType())) {
                metadata.put("title", newName);
            } else {
                metadata.put("name", newName);
            }
            
            // Create updated node
            Node updatedNode = new Node(nodeId, currentNode.getNodeType(), metadata);
            graph.getNodes().put(nodeId, updatedNode);
            
            System.out.println("Node '" + nodeId + "' updated successfully!");
            saveGraph();
        }
    }
    
    /**
     * Add a new edge
     */
    private void addEdge() {
        displayAvailableNodes(null, "Available Nodes:");
        
        System.out.print(BOLD + "Enter source node ID: " + RESET);
        String fromId = scanner.nextLine().trim();
        
        System.out.print(BOLD + "Enter target node ID: " + RESET);
        String toId = scanner.nextLine().trim();
        
        if (!graph.getNodes().containsKey(fromId)) {
            System.out.println("Error: Source node '" + fromId + "' not found!");
            return;
        }
        
        if (!graph.getNodes().containsKey(toId)) {
            System.out.println("Error: Target node '" + toId + "' not found!");
            return;
        }
        
        System.out.print("Enter edge weight: ");
        double weight = Double.parseDouble(scanner.nextLine().trim());
        
        // Display edge type choices
        StringBuilder typeMenu = new StringBuilder();
        typeMenu.append(BOLD).append("Select Edge Type:").append(RESET).append("\n\n")
                .append(BOLD).append("1.").append(RESET).append(" ").append(GREEN).append("LISTENS_TO").append(RESET).append(" - User listens to song\n")
                .append(BOLD).append("2.").append(RESET).append(" ").append(BLUE).append("CREATED_BY").append(RESET).append(" - Song created by artist\n")
                .append(BOLD).append("3.").append(RESET).append(" ").append(YELLOW).append("BELONGS_TO").append(RESET).append(" - Artist/genre belongs to genre/artist\n")
                .append(BOLD).append("4.").append(RESET).append(" ").append(CYAN).append("SIMILAR_TO").append(RESET).append(" - Song similarity\n")
                .append(BOLD).append("5.").append(RESET).append(" ").append(RED).append("FRIEND").append(RESET).append(" - User friendship\n")
                .append(BOLD).append("6.").append(RESET).append(" ").append(YELLOW).append("INFLUENCED_BY").append(RESET).append(" - Artist influence\n\n")
                .append(BOLD).append("Enter your choice (1-6): ").append(RESET);
        
        System.out.println(StringUtils.beautify(typeMenu.toString()));
        System.out.print(BOLD + "> " + RESET);
        String choice = scanner.nextLine().trim();
        
        String edgeType;
        switch (choice) {
            case "1" -> edgeType = "LISTENS_TO";
            case "2" -> edgeType = "CREATED_BY";
            case "3" -> edgeType = "BELONGS_TO";
            case "4" -> edgeType = "SIMILAR_TO";
            case "5" -> edgeType = "FRIEND";
            case "6" -> edgeType = "INFLUENCED_BY";
            default -> {
                System.out.println(StringUtils.beautify("Error: Invalid choice! Please enter a number between 1-6.", StringUtils.BorderColor.RED));
                return;
            }
        }
        
        Edge newEdge = new Edge(fromId, toId, weight, edgeType);
        graph.addEdge(newEdge);
        
        System.out.println("Edge added successfully!");
        saveGraph();
    }
    
    /**
     * Remove an edge
     */
    private void removeEdge() {
        // First show all available edges
        listAllEdges();
        
        System.out.print(BOLD + "Enter source node ID: " + RESET);
        String fromId = scanner.nextLine().trim();
        
        System.out.print(BOLD + "Enter target node ID: " + RESET);
        String toId = scanner.nextLine().trim();
        
        if (!graph.getNodes().containsKey(fromId) || !graph.getNodes().containsKey(toId)) {
            System.out.println(StringUtils.beautify("Error: One or both nodes not found!", StringUtils.BorderColor.RED));
            return;
        }
        
        // Remove edge in both directions
        boolean removed1 = graph.getNeighbors(fromId).removeIf(neighbor -> neighbor.getNodeId().equals(toId));
        boolean removed2 = graph.getNeighbors(toId).removeIf(neighbor -> neighbor.getNodeId().equals(fromId));
        
        if (removed1 || removed2) {
            String successMessage = GREEN + "Success!" + RESET + "\nEdge between '" + fromId + "' and '" + toId + "' removed successfully!";
            System.out.println(StringUtils.beautify(successMessage, StringUtils.BorderColor.BLUE));
            saveGraph();
        } else {
            System.out.println(StringUtils.beautify("Error: No edge found between '" + fromId + "' and '" + toId + "'!", StringUtils.BorderColor.RED));
        }
    }
    
    /**
     * Update an edge
     */
    private void updateEdge() {
        // First show all available edges
        listAllEdges();
        
        System.out.print(BOLD + "Enter source node ID: " + RESET);
        String fromId = scanner.nextLine().trim();
        
        System.out.print(BOLD + "Enter target node ID: " + RESET);
        String toId = scanner.nextLine().trim();
        
        if (!graph.getNodes().containsKey(fromId) || !graph.getNodes().containsKey(toId)) {
            System.out.println(StringUtils.beautify("Error: One or both nodes not found!", StringUtils.BorderColor.RED));
            return;
        }
        
        // Find existing edge
        Neighbor existingNeighbor = null;
        for (Neighbor neighbor : graph.getNeighbors(fromId)) {
            if (neighbor.getNodeId().equals(toId)) {
                existingNeighbor = neighbor;
                break;
            }
        }
        
        if (existingNeighbor == null) {
            System.out.println(StringUtils.beautify("Error: No edge found between '" + fromId + "' and '" + toId + "'!", StringUtils.BorderColor.RED));
            return;
        }
        
        System.out.println("Current edge: weight=" + existingNeighbor.getWeight() + 
                         ", type=" + existingNeighbor.getEdgeType());
        
        System.out.print(BOLD + "Enter new weight (press Enter to keep current): " + RESET);
        String weightStr = scanner.nextLine().trim();
        double newWeight = weightStr.isEmpty() ? existingNeighbor.getWeight() : Double.parseDouble(weightStr);
        
        // Display edge type choices for update
        StringBuilder typeMenu = new StringBuilder();
        typeMenu.append(BOLD).append("Select New Edge Type (or press Enter to keep current):").append(RESET).append("\n\n")
                .append(BOLD).append("1.").append(RESET).append(" ").append(GREEN).append("LISTENS_TO").append(RESET).append(" - User listens to song\n")
                .append(BOLD).append("2.").append(RESET).append(" ").append(BLUE).append("CREATED_BY").append(RESET).append(" - Song created by artist\n")
                .append(BOLD).append("3.").append(RESET).append(" ").append(YELLOW).append("BELONGS_TO").append(RESET).append(" - Artist/genre belongs to genre/artist\n")
                .append(BOLD).append("4.").append(RESET).append(" ").append(CYAN).append("SIMILAR_TO").append(RESET).append(" - Song similarity\n")
                .append(BOLD).append("5.").append(RESET).append(" ").append(RED).append("FRIEND").append(RESET).append(" - User friendship\n")
                .append(BOLD).append("6.").append(RESET).append(" ").append(YELLOW).append("INFLUENCED_BY").append(RESET).append(" - Artist influence\n")
                .append(BOLD).append("0.").append(RESET).append(" Keep current type\n\n")
                .append(BOLD).append("Enter your choice (0-6): ").append(RESET);
        
        System.out.println(StringUtils.beautify(typeMenu.toString()));
        System.out.print(BOLD + "> " + RESET);
        String choice = scanner.nextLine().trim();
        
        String newType = existingNeighbor.getEdgeType(); // Default to current
        if (!choice.isEmpty()) {
            switch (choice) {
                case "1" -> newType = "LISTENS_TO";
                case "2" -> newType = "CREATED_BY";
                case "3" -> newType = "BELONGS_TO";
                case "4" -> newType = "SIMILAR_TO";
                case "5" -> newType = "FRIEND";
                case "6" -> newType = "INFLUENCED_BY";
                case "0" -> newType = existingNeighbor.getEdgeType();
                default -> {
                    System.out.println(StringUtils.beautify("Error: Invalid choice! Please enter a number between 0-6.", StringUtils.BorderColor.RED));
                    return;
                }
            }
        }
        
        // Remove old edge and add new one
        removeEdgeHelper(fromId, toId);
        Edge updatedEdge = new Edge(fromId, toId, newWeight, newType);
        graph.addEdge(updatedEdge);
        
        String successMessage = GREEN + "Success!" + RESET + "\nEdge updated successfully!";
        System.out.println(StringUtils.beautify(successMessage, StringUtils.BorderColor.BLUE));
        saveGraph();
    }
    
    /**
     * Helper method to remove edge
     */
    private void removeEdgeHelper(String fromId, String toId) {
        graph.getNeighbors(fromId).removeIf(neighbor -> neighbor.getNodeId().equals(toId));
        graph.getNeighbors(toId).removeIf(neighbor -> neighbor.getNodeId().equals(fromId));
    }
    
    /**
     * List all nodes
     */
    private void listAllNodes() {
        System.out.println("\nALL NODES:");
        System.out.println("==========");
        
        Map<String, List<Node>> nodesByType = new HashMap<>();
        for (Node node : graph.getNodes().values()) {
            nodesByType.computeIfAbsent(node.getNodeType(), _ -> new ArrayList<>()).add(node);
        }
        
        for (String type : Arrays.asList("USER", "SONG", "ARTIST", "GENRE")) {
            if (nodesByType.containsKey(type)) {
                System.out.println("\n" + type + " nodes:");
                for (Node node : nodesByType.get(type)) {
                    String name = GraphRenderer.getNodeDisplayName(node);
                    System.out.println("  " + node.getNodeId() + " (" + name + ")");
                }
            }
        }
    }
    
    /**
     * List all edges
     */
    private void listAllEdges() {
        System.out.println("\nALL EDGES:");
        System.out.println("==========");
        
        Set<String> processedEdges = new HashSet<>();
        for (String nodeId : graph.getAdjacencyList().keySet()) {
            for (Neighbor neighbor : graph.getNeighbors(nodeId)) {
                String edgeKey1 = nodeId + "-" + neighbor.getNodeId();
                String edgeKey2 = neighbor.getNodeId() + "-" + nodeId;
                
                if (!processedEdges.contains(edgeKey1) && !processedEdges.contains(edgeKey2)) {
                    System.out.println("  " + nodeId + " <-> " + neighbor.getNodeId() + 
                                     " (weight: " + neighbor.getWeight() + 
                                     ", type: " + neighbor.getEdgeType() + ")");
                    processedEdges.add(edgeKey1);
                }
            }
        }
    }
    
    /**
     * Search nodes
     */
    private void searchNodes() {
        // Show search options
        StringBuilder searchInfo = new StringBuilder();
        searchInfo.append(BOLD).append("Search Options:").append(RESET).append("\n\n")
                  .append("You can search by:\n")
                  .append("- Node ID (e.g., U1, S1, A1, G1)\n")
                  .append("- Node name/title\n")
                  .append("- Partial matches are supported\n\n")
                  .append(BOLD).append("Available Node Types:").append(RESET).append("\n")
                  .append("- ").append(GREEN).append("USER").append(RESET).append(" - Music listeners\n")
                  .append("- ").append(BLUE).append("SONG").append(RESET).append(" - Music tracks\n")
                  .append("- ").append(YELLOW).append("ARTIST").append(RESET).append(" - Musicians/Bands\n")
                  .append("- ").append(CYAN).append("GENRE").append(RESET).append(" - Music categories");
        
        System.out.println(StringUtils.beautify(searchInfo.toString()));
        
        System.out.print(BOLD + "Enter search term: " + RESET);
        String searchTerm = scanner.nextLine().trim().toLowerCase();
        
        StringBuilder results = new StringBuilder();
        results.append(BOLD).append("Search Results for: '").append(searchTerm).append("'").append(RESET).append("\n\n");
        
        boolean found = false;
        for (Node node : graph.getNodes().values()) {
            String name = GraphRenderer.getNodeDisplayName(node).toLowerCase();
            if (node.getNodeId().toLowerCase().contains(searchTerm) || name.contains(searchTerm)) {
                String typeColor = switch (node.getNodeType()) {
                    case "USER" -> GREEN;
                    case "SONG" -> BLUE;
                    case "ARTIST" -> YELLOW;
                    case "GENRE" -> CYAN;
                    default -> RESET;
                };
                results.append("- ").append(typeColor).append(node.getNodeType()).append(RESET)
                       .append(": ").append(BOLD).append(node.getNodeId()).append(RESET)
                       .append(" - ").append(GraphRenderer.getNodeDisplayName(node)).append("\n");
                found = true;
            }
        }
        
        if (!found) {
            results.append(RED).append("No nodes found matching '").append(searchTerm).append("'").append(RESET);
        }
        
        System.out.println(StringUtils.beautify(results.toString()));
    }
    
    /**
     * Show user history
     */
    private void showUserHistory() {
        displayAvailableNodes("USER", "Available Users:");
        
        System.out.print(BOLD + "Enter user ID: " + RESET);
        String userId = scanner.nextLine().trim();
        
        if (!graph.getNodes().containsKey(userId)) {
            System.out.println(StringUtils.beautify("Error: User ID '" + userId + "' not found!", StringUtils.BorderColor.RED));
            return;
        }
        
        Node userNode = graph.getNode(userId);
        if (!"USER".equals(userNode.getNodeType())) {
            System.out.println("Error: '" + userId + "' is not a user node!");
            return;
        }
        
        Set<String> userHistory = RecommendationEngine.filterUserHistory(userId, graph);
        
        System.out.println("\nLISTENING HISTORY for " + userId + ":");
        System.out.println("====================================");
        
        if (userHistory.isEmpty()) {
            System.out.println("  No listening history found.");
        } else {
            for (String songId : userHistory) {
                Node songNode = graph.getNode(songId);
                String songName = GraphRenderer.getNodeDisplayName(songNode);
                System.out.println("  " + GREEN + "*" + RESET + " " + songId + " (" + songName + ")");
            }
        }
    }
    
    /**
     * Display available nodes of a specific type
     */
    private void displayAvailableNodes(String nodeType, String title) {
        StringBuilder nodeList = new StringBuilder();
        nodeList.append(BOLD).append(title).append(RESET).append("\n\n");
        
        boolean hasNodes = false;
        for (Node node : graph.getNodes().values()) {
            if (nodeType == null || nodeType.equals(node.getNodeType())) {
                hasNodes = true;
                String displayName = GraphRenderer.getNodeDisplayName(node);
                String typeColor = switch (node.getNodeType()) {
                    case "USER" -> GREEN;
                    case "SONG" -> BLUE;
                    case "ARTIST" -> YELLOW;
                    case "GENRE" -> CYAN;
                    default -> RESET;
                };
                nodeList.append("- ").append(typeColor).append(node.getNodeId()).append(RESET)
                       .append(" (").append(node.getNodeType()).append(") - ").append(displayName).append("\n");
            }
        }
        
        if (!hasNodes) {
            String message = nodeType == null ? "No nodes found in the system!" : 
                           "No " + nodeType.toLowerCase() + " nodes found in the system!";
            System.out.println(StringUtils.beautify(message, StringUtils.BorderColor.RED));
        } else {
            System.out.println(StringUtils.beautify(nodeList.toString()));
        }
    }
    
    /**
     * Get user ID for recommendations with available user display
     * @return Selected user ID or null if cancelled/no users
     */
    private String getUserForRecommendations() {
        // Display available users
        StringBuilder userList = new StringBuilder();
        userList.append(BOLD).append("Available Users:").append(RESET).append("\n\n");
        
        boolean hasUsers = false;
        for (Node node : graph.getNodes().values()) {
            if ("USER".equals(node.getNodeType())) {
                hasUsers = true;
                String displayName = GraphRenderer.getNodeDisplayName(node);
                userList.append("- ").append(GREEN).append(node.getNodeId()).append(RESET)
                       .append(" - ").append(displayName).append("\n");
            }
        }
        
        if (!hasUsers) {
            System.out.println(StringUtils.beautify("No users found in the system!", StringUtils.BorderColor.RED));
            return null;
        }
        
        System.out.println(StringUtils.beautify(userList.toString()));
        System.out.print(BOLD + "Enter user ID for recommendations: " + RESET);
        String userId = scanner.nextLine().trim();
        
        if (!graph.getNodes().containsKey(userId)) {
            System.out.println(StringUtils.beautify("Error: User ID '" + userId + "' not found!", StringUtils.BorderColor.RED));
            return null;
        }
        
        Node userNode = graph.getNode(userId);
        if (!"USER".equals(userNode.getNodeType())) {
            System.out.println(StringUtils.beautify("Error: '" + userId + "' is not a user node!", StringUtils.BorderColor.RED));
            return null;
        }
        
        return userId;
    }
    
    /**
     * Generate recommendations for a specific user
     * @param userId The user ID to generate recommendations for
     * @return List of recommendations
     */
    private List<Recommendation> generateRecommendationsForUser(String userId) {
        System.out.print(BOLD + "Enter maximum depth (default 3): " + RESET);
        String depthStr = scanner.nextLine().trim();
        int maxDepth = depthStr.isEmpty() ? 3 : Integer.parseInt(depthStr);
        
        // Generate recommendations
        Set<String> userHistory = RecommendationEngine.filterUserHistory(userId, graph);
        List<Recommendation> recommendations = RecommendationEngine.generateRecommendations(
            userId, maxDepth, graph, userHistory);
        
        // Display beautified recommendation summary
        System.out.println("\n" + OutputFormatter.generateRecommendationSummary(userId, recommendations, graph));
        
        // Show detailed results directly
        System.out.println("\nUser History for " + userId + ": " + userHistory);
        System.out.println("\n" + OutputFormatter.formatOutput(recommendations));
        
        return recommendations;
    }
    
    /**
     * Backup data
     */
    private void backupData() {
        GraphDataManager.backupData();
    }
    
    /**
     * Exit application
     */
    private void exitApplication() {
        System.out.println("Saving data and exiting...");
        saveGraph();
        
        String farewell = BOLD + CYAN + "Thank you for using the Music Recommendation System!" + RESET;
        System.out.println(StringUtils.beautify(farewell, StringUtils.BorderColor.BLUE));
        running = false;
    }
    
    /**
     * Wait for user to press Enter
     */
    private void waitForEnter() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }
}
