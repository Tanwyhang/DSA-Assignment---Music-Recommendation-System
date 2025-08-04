package src;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import javax.swing.*;

/**
 * Interactive draggable Swing-based graph visualizer
 * Provides GUI visualization with draggable nodes and user connection highlighting
 */
public class GraphVisualizerSwing {
    private static JFrame instance = null;
    
    /**
     * Show graph with recommendations highlighted (singleton pattern)
     * @param graph The graph to visualize
     * @param recommendations List of recommendations to highlight
     * @param targetUser Target user for context
     */
    public static void showGraph(Graph graph, List<Recommendation> recommendations, String targetUser) {
        SwingUtilities.invokeLater(() -> {
            if (instance != null) {
                instance.dispose();
            }
            
            instance = new JFrame("Interactive Music Recommendation Graph - User: " + targetUser);
            instance.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            instance.setSize(1400, 900);
            instance.getContentPane().setBackground(new Color(20, 20, 30)); // Dark window background
            
            // Create main content with split pane
            JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
            splitPane.setResizeWeight(0.75); // Give 75% to graph, 25% to summary
            splitPane.setBackground(new Color(20, 20, 30));
            splitPane.setBorder(BorderFactory.createLineBorder(new Color(255, 105, 180), 1));
            
            // Graph panel
            InteractiveGraphPanel graphPanel = new InteractiveGraphPanel(graph, recommendations, targetUser);
            splitPane.setLeftComponent(graphPanel);
            
            // Summary panel
            RecommendationSummaryPanel summaryPanel = new RecommendationSummaryPanel(graph, recommendations, targetUser);
            splitPane.setRightComponent(summaryPanel);
            
            instance.add(splitPane);
            
            instance.setLocationRelativeTo(null);
            instance.setVisible(true);
        });
    }
    
    /**
     * Show graph without recommendations (singleton pattern)
     * @param graph The graph to visualize
     */
    public static void showGraph(Graph graph) {
        SwingUtilities.invokeLater(() -> {
            if (instance != null) {
                instance.dispose();
            }
            
            instance = new JFrame("Interactive Music Recommendation Graph");
            instance.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            instance.setSize(1200, 800);
            instance.getContentPane().setBackground(new Color(20, 20, 30)); // Dark window background
            
            InteractiveGraphPanel panel = new InteractiveGraphPanel(graph, null, null);
            instance.add(panel);
            
            instance.setLocationRelativeTo(null);
            instance.setVisible(true);
        });
    }
    
    /**
     * Interactive draggable panel for graph visualization
     */
    static class InteractiveGraphPanel extends JPanel {
        private final Graph graph;
        private final List<Recommendation> recommendations;
        private final String targetUser;
        private final Map<String, Point> nodePositions;
        private String draggedNode = null;
        private Point dragOffset = null;
        private String highlightedUser = null;
        private boolean showUserConnections = false;
        
        // Pan/Hand tool variables
        private Point panOffset = new Point(0, 0);
        private Point panStartPoint = null;
        private boolean isPanMode = false;
        
        // UI Components
        private JComboBox<String> userSelector;
        private JToggleButton highlightToggle;
        private JToggleButton panToggle;
        private JButton resetButton;
        
        public InteractiveGraphPanel(Graph graph, List<Recommendation> recommendations, String targetUser) {
            this.graph = graph;
            this.recommendations = recommendations;
            this.targetUser = targetUser;
            this.nodePositions = calculateNodePositions();
            this.highlightedUser = targetUser;
            
            setBackground(new Color(25, 25, 35)); // Dark background
            setLayout(new BorderLayout());
            
            setupUI();
            setupMouseListeners();
        }
        
        /**
         * Setup UI controls
         */
        @SuppressWarnings("unused")
        private void setupUI() {
            JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            controlPanel.setBackground(new Color(40, 40, 50)); // Dark control panel
            controlPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(255, 105, 180)), // Pink bottom border
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
            ));
            
            // User selector dropdown
            JLabel userLabel = new JLabel("Highlight User:");
            userLabel.setForeground(new Color(255, 182, 193)); // Light pink text
            userLabel.setFont(new Font("Arial", Font.BOLD, 12));
            controlPanel.add(userLabel);
            
            userSelector = new JComboBox<>();
            userSelector.setBackground(new Color(60, 60, 70));
            userSelector.setForeground(new Color(255, 182, 193));
            userSelector.setBorder(BorderFactory.createLineBorder(new Color(255, 105, 180), 1));
            userSelector.setFont(new Font("Arial", Font.PLAIN, 11));
            userSelector.addItem("None");
            
            // Populate with users
            for (Node node : graph.getNodes().values()) {
                if ("USER".equals(node.getNodeType())) {
                    userSelector.addItem(node.getNodeId());
                }
            }
            
            if (targetUser != null) {
                userSelector.setSelectedItem(targetUser);
            }
            
            userSelector.addActionListener(e -> {
                String selected = (String) userSelector.getSelectedItem();
                if ("None".equals(selected)) {
                    highlightedUser = null;
                } else {
                    highlightedUser = selected;
                }
                repaint();
            });
            controlPanel.add(userSelector);
            
            // Toggle button for highlighting connections
            highlightToggle = new JToggleButton("Show Connections", false);
            highlightToggle.setBackground(new Color(70, 70, 80));
            highlightToggle.setForeground(new Color(255, 182, 193));
            highlightToggle.setBorder(BorderFactory.createLineBorder(new Color(255, 105, 180), 1));
            highlightToggle.setFont(new Font("Arial", Font.BOLD, 10));
            highlightToggle.setFocusPainted(false);
            highlightToggle.addActionListener(e -> {
                showUserConnections = highlightToggle.isSelected();
                repaint();
            });
            controlPanel.add(highlightToggle);
            
            // Pan/Hand tool toggle
            panToggle = new JToggleButton("Hand Tool", false);
            panToggle.setBackground(new Color(70, 70, 80));
            panToggle.setForeground(new Color(255, 182, 193));
            panToggle.setBorder(BorderFactory.createLineBorder(new Color(255, 105, 180), 1));
            panToggle.setFont(new Font("Arial", Font.BOLD, 10));
            panToggle.setFocusPainted(false);
            panToggle.addActionListener(e -> {
                isPanMode = panToggle.isSelected();
                if (isPanMode) {
                    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                } else {
                    setCursor(Cursor.getDefaultCursor());
                }
            });
            controlPanel.add(panToggle);
            
            // Reset positions button
            resetButton = new JButton("Reset Layout");
            resetButton.setBackground(new Color(255, 105, 180));
            resetButton.setForeground(Color.WHITE);
            resetButton.setBorder(BorderFactory.createLineBorder(new Color(255, 20, 147), 2));
            resetButton.setFont(new Font("Arial", Font.BOLD, 10));
            resetButton.setFocusPainted(false);
            resetButton.addActionListener(e -> {
                nodePositions.clear();
                nodePositions.putAll(calculateNodePositions());
                panOffset = new Point(0, 0);
                repaint();
            });
            controlPanel.add(resetButton);
            
            // Instructions
            JLabel instructions = new JLabel("  |  Drag nodes to move them  |  Use Hand Tool to pan the graph  |  Use controls to highlight connections");
            instructions.setFont(new Font("Arial", Font.ITALIC, 11));
            instructions.setForeground(new Color(200, 200, 210)); // Light gray text
            controlPanel.add(instructions);
            
            add(controlPanel, BorderLayout.NORTH);
        }
        
        /**
         * Setup mouse listeners for dragging nodes and panning
         */
        private void setupMouseListeners() {
            MouseAdapter mouseHandler = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (isPanMode) {
                        // Start panning
                        panStartPoint = e.getPoint();
                        setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
                    } else {
                        // Find which node was clicked for dragging
                        for (Map.Entry<String, Point> entry : nodePositions.entrySet()) {
                            Point pos = entry.getValue();
                            Point adjustedPos = new Point(pos.x + panOffset.x, pos.y + panOffset.y);
                            if (isPointInNode(e.getPoint(), adjustedPos)) {
                                draggedNode = entry.getKey();
                                dragOffset = new Point(e.getX() - adjustedPos.x, e.getY() - adjustedPos.y);
                                setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
                                break;
                            }
                        }
                    }
                }
                
                @Override
                public void mouseDragged(MouseEvent e) {
                    if (isPanMode && panStartPoint != null) {
                        // Pan the entire graph
                        int deltaX = e.getX() - panStartPoint.x;
                        int deltaY = e.getY() - panStartPoint.y;
                        panOffset.x += deltaX;
                        panOffset.y += deltaY;
                        panStartPoint = e.getPoint();
                        repaint();
                    } else if (draggedNode != null && dragOffset != null) {
                        // Drag individual node
                        Point newPos = new Point(e.getX() - dragOffset.x - panOffset.x, e.getY() - dragOffset.y - panOffset.y);
                        
                        // Keep nodes within reasonable bounds (relative to their original space)
                        newPos.x = Math.max(-panOffset.x + 10, Math.min(1200 - panOffset.x - 40, newPos.x));
                        newPos.y = Math.max(-panOffset.y + 60, Math.min(800 - panOffset.y - 60, newPos.y));
                        
                        nodePositions.put(draggedNode, newPos);
                        repaint();
                    }
                }
                
                @Override
                public void mouseReleased(MouseEvent e) {
                    if (isPanMode) {
                        panStartPoint = null;
                        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    } else {
                        draggedNode = null;
                        dragOffset = null;
                        setCursor(Cursor.getDefaultCursor());
                    }
                }
                
                @Override
                public void mouseMoved(MouseEvent e) {
                    if (isPanMode) {
                        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    } else {
                        // Change cursor when hovering over nodes
                        boolean overNode = false;
                        for (Point pos : nodePositions.values()) {
                            Point adjustedPos = new Point(pos.x + panOffset.x, pos.y + panOffset.y);
                            if (isPointInNode(e.getPoint(), adjustedPos)) {
                                overNode = true;
                                break;
                            }
                        }
                        setCursor(overNode ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : 
                                           Cursor.getDefaultCursor());
                    }
                }
            };
            
            addMouseListener(mouseHandler);
            addMouseMotionListener(mouseHandler);
        }
        
        /**
         * Check if point is within a node
         */
        private boolean isPointInNode(Point point, Point nodePos) {
            return point.distance(new Point(nodePos.x + 15, nodePos.y + 15)) <= 20;
        }
        
        /**
         * Calculate initial positions for all nodes in the graph
         */
        private Map<String, Point> calculateNodePositions() {
            Map<String, Point> positions = new HashMap<>();
            Map<String, List<Node>> nodesByType = groupNodesByType();
            
            int x = 80;
            int spacing = 200;
            
            // Position nodes by type in columns
            for (String type : Arrays.asList("USER", "SONG", "ARTIST", "GENRE")) {
                if (nodesByType.containsKey(type)) {
                    List<Node> nodes = nodesByType.get(type);
                    int startY = 100;
                    int ySpacing = Math.max(40, Math.min(60, (600) / Math.max(1, nodes.size())));
                    
                    for (int i = 0; i < nodes.size(); i++) {
                        Node node = nodes.get(i);
                        positions.put(node.getNodeId(), new Point(x, startY + i * ySpacing));
                    }
                    x += spacing;
                }
            }
            
            return positions;
        }
        
        /**
         * Group nodes by type
         */
        private Map<String, List<Node>> groupNodesByType() {
            Map<String, List<Node>> nodesByType = new HashMap<>();
            for (Node node : graph.getNodes().values()) {
                String type = node.getNodeType();
                nodesByType.computeIfAbsent(type, _ -> new ArrayList<>()).add(node);
            }
            return nodesByType;
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Draw edges first
            drawEdges(g2d);
            
            // Draw nodes
            drawNodes(g2d);
            
            // Draw legend
            drawLegend(g2d);
        }
        
        /**
         * Draw edges with highlighting for user connections
         */
        private void drawEdges(Graphics2D g2d) {
            Set<String> drawnEdges = new HashSet<>();
            
            for (String nodeId : graph.getAdjacencyList().keySet()) {
                Point fromPos = nodePositions.get(nodeId);
                if (fromPos == null) continue;
                
                // Apply pan offset
                Point adjustedFromPos = new Point(fromPos.x + panOffset.x, fromPos.y + panOffset.y);
                
                List<Neighbor> neighbors = graph.getNeighbors(nodeId);
                for (Neighbor neighbor : neighbors) {
                    String edgeKey1 = nodeId + "-" + neighbor.getNodeId();
                    String edgeKey2 = neighbor.getNodeId() + "-" + nodeId;
                    
                    if (!drawnEdges.contains(edgeKey1) && !drawnEdges.contains(edgeKey2)) {
                        Point toPos = nodePositions.get(neighbor.getNodeId());
                        if (toPos != null) {
                            // Apply pan offset
                            Point adjustedToPos = new Point(toPos.x + panOffset.x, toPos.y + panOffset.y);
                            
                            // Determine edge color and thickness
                            boolean isRecommendationPath = isPartOfRecommendationPath(nodeId, neighbor.getNodeId());
                            boolean isUserConnection = showUserConnections && highlightedUser != null &&
                                (nodeId.equals(highlightedUser) || neighbor.getNodeId().equals(highlightedUser));
                            
                            if (isRecommendationPath) {
                                g2d.setColor(new Color(255, 20, 147)); // Deep pink for recommendation paths
                                g2d.setStroke(new BasicStroke(4));
                            } else if (isUserConnection) {
                                g2d.setColor(new Color(255, 182, 193)); // Light pink for user connections
                                g2d.setStroke(new BasicStroke(3));
                            } else {
                                g2d.setColor(new Color(100, 100, 120)); // Dark gray for regular edges
                                g2d.setStroke(new BasicStroke(1));
                            }
                            
                            g2d.drawLine(adjustedFromPos.x + 15, adjustedFromPos.y + 15, 
                                       adjustedToPos.x + 15, adjustedToPos.y + 15);
                            drawnEdges.add(edgeKey1);
                        }
                    }
                }
            }
        }
        
        /**
         * Check if edge is part of a recommendation path
         */
        private boolean isPartOfRecommendationPath(String node1, String node2) {
            if (recommendations == null) return false;
            
            for (Recommendation rec : recommendations) {
                List<String> path = rec.getPath();
                for (int i = 0; i < path.size() - 1; i++) {
                    String from = path.get(i);
                    String to = path.get(i + 1);
                    if ((from.equals(node1) && to.equals(node2)) || 
                        (from.equals(node2) && to.equals(node1))) {
                        return true;
                    }
                }
            }
            return false;
        }
        
        /**
         * Draw all nodes with highlighting
         */
        private void drawNodes(Graphics2D g2d) {
            for (Node node : graph.getNodes().values()) {
                Point pos = nodePositions.get(node.getNodeId());
                if (pos == null) continue;
                
                // Apply pan offset
                Point adjustedPos = new Point(pos.x + panOffset.x, pos.y + panOffset.y);
                
                // Determine node color and highlighting
                Color nodeColor = getNodeColor(node.getNodeType());
                boolean isHighlighted = node.getNodeId().equals(highlightedUser);
                boolean isConnectedToHighlighted = showUserConnections && highlightedUser != null && 
                    isConnectedToUser(node.getNodeId(), highlightedUser);
                
                // Draw highlight ring for target user
                if (isHighlighted) {
                    g2d.setColor(new Color(255, 20, 147)); // Deep pink highlight
                    g2d.fillOval(adjustedPos.x - 8, adjustedPos.y - 8, 46, 46);
                    g2d.setColor(new Color(255, 182, 193)); // Light pink border
                    g2d.setStroke(new BasicStroke(3));
                    g2d.drawOval(adjustedPos.x - 8, adjustedPos.y - 8, 46, 46);
                }
                
                // Draw connection highlight
                if (isConnectedToHighlighted && !isHighlighted) {
                    g2d.setColor(new Color(255, 105, 180, 150)); // Semi-transparent pink
                    g2d.fillOval(adjustedPos.x - 5, adjustedPos.y - 5, 40, 40);
                }
                
                // Draw main node
                g2d.setColor(nodeColor);
                g2d.fillOval(adjustedPos.x, adjustedPos.y, 30, 30);
                g2d.setColor(new Color(255, 182, 193)); // Light pink border for all nodes
                g2d.setStroke(new BasicStroke(2));
                g2d.drawOval(adjustedPos.x, adjustedPos.y, 30, 30);
                
                // Draw node label
                g2d.setFont(new Font("Arial", Font.BOLD, 9));
                String label = node.getNodeId();
                FontMetrics fm = g2d.getFontMetrics();
                int labelWidth = fm.stringWidth(label);
                g2d.setColor(Color.WHITE); // White text for dark theme
                g2d.drawString(label, adjustedPos.x + 15 - labelWidth/2, adjustedPos.y - 8);
                
                // Draw node name/title below
                String name = getNodeDisplayName(node);
                if (!name.equals(node.getNodeId())) {
                    g2d.setFont(new Font("Arial", Font.PLAIN, 8));
                    fm = g2d.getFontMetrics();
                    if (name.length() > 12) name = name.substring(0, 9) + "...";
                    labelWidth = fm.stringWidth(name);
                    g2d.setColor(new Color(200, 200, 210)); // Light gray for secondary text
                    g2d.drawString(name, adjustedPos.x + 15 - labelWidth/2, adjustedPos.y + 45);
                }
            }
        }
        
        /**
         * Check if a node is connected to the specified user
         */
        private boolean isConnectedToUser(String nodeId, String userId) {
            if (nodeId.equals(userId)) return false;
            
            List<Neighbor> neighbors = graph.getNeighbors(userId);
            for (Neighbor neighbor : neighbors) {
                if (neighbor.getNodeId().equals(nodeId)) {
                    return true;
                }
            }
            return false;
        }
        
        /**
         * Get color for node type - Dark theme with pinkish accents
         */
        private Color getNodeColor(String nodeType) {
            return switch (nodeType) {
                case "USER" -> new Color(138, 43, 226);      // Blue Violet
                case "SONG" -> new Color(255, 20, 147);      // Deep Pink  
                case "ARTIST" -> new Color(255, 105, 180);   // Hot Pink
                case "GENRE" -> new Color(199, 21, 133);     // Medium Violet Red
                default -> new Color(128, 128, 128);         // Gray
            };
        }
        
        /**
         * Get display name for node
         */
        private String getNodeDisplayName(Node node) {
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
         * Draw legend and information - Dark theme styling
         */
        private void drawLegend(Graphics2D g2d) {
            int x = getWidth() - 200;
            int y = 80;
            
            // Background for legend - Dark with pink border
            g2d.setColor(new Color(40, 40, 50, 220)); // Semi-transparent dark background
            g2d.fillRoundRect(x - 10, y - 20, 180, 160, 10, 10);
            g2d.setColor(new Color(255, 105, 180)); // Pink border
            g2d.setStroke(new BasicStroke(2));
            g2d.drawRoundRect(x - 10, y - 20, 180, 160, 10, 10);
            
            g2d.setFont(new Font("Arial", Font.BOLD, 12));
            g2d.setColor(new Color(255, 182, 193)); // Light pink title
            g2d.drawString("Legend:", x, y);
            
            y += 20;
            String[] types = {"USER", "SONG", "ARTIST", "GENRE"};
            Color[] colors = {
                new Color(138, 43, 226),   // Blue Violet
                new Color(255, 20, 147),   // Deep Pink
                new Color(255, 105, 180),  // Hot Pink
                new Color(199, 21, 133)    // Medium Violet Red
            };
            
            for (int i = 0; i < types.length; i++) {
                g2d.setColor(colors[i]);
                g2d.fillOval(x, y, 15, 15);
                g2d.setColor(new Color(255, 182, 193)); // Light pink border
                g2d.setStroke(new BasicStroke(1));
                g2d.drawOval(x, y, 15, 15);
                g2d.setFont(new Font("Arial", Font.PLAIN, 10));
                g2d.setColor(Color.WHITE); // White text
                g2d.drawString(types[i], x + 20, y + 12);
                y += 18;
            }
            
            y += 10;
            
            // Edge legend
            if (recommendations != null && !recommendations.isEmpty()) {
                g2d.setColor(new Color(255, 20, 147)); // Deep pink for recommendation paths
                g2d.setStroke(new BasicStroke(3));
                g2d.drawLine(x, y, x + 15, y);
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Arial", Font.PLAIN, 10));
                g2d.drawString("Recommendation Path", x + 20, y + 5);
                y += 18;
            }
            
            if (showUserConnections) {
                g2d.setColor(new Color(255, 182, 193)); // Light pink for user connections
                g2d.setStroke(new BasicStroke(3));
                g2d.drawLine(x, y, x + 15, y);
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Arial", Font.PLAIN, 10));
                g2d.drawString("User Connections", x + 20, y + 5);
            }
        }
    }
    
    /**
     * Panel for displaying recommendation summary
     */
    static class RecommendationSummaryPanel extends JPanel {
        private final Graph graph;
        private final List<Recommendation> recommendations;
        private final String targetUser;
        
        public RecommendationSummaryPanel(Graph graph, List<Recommendation> recommendations, String targetUser) {
            this.graph = graph;
            this.recommendations = recommendations;
            this.targetUser = targetUser;
            
            setLayout(new BorderLayout());
            setBackground(new Color(30, 30, 40)); // Dark background
            setBorder(BorderFactory.createMatteBorder(0, 2, 0, 0, new Color(255, 105, 180))); // Pink left border
            setupSummaryPanel();
        }
        
        @SuppressWarnings("unused")
        private void setupSummaryPanel() {
            // Title
            JLabel titleLabel = new JLabel("<html><h2 style='color: #FFB6C1;'>Recommendation Summary</h2></html>");
            titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
            titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            titleLabel.setOpaque(true);
            titleLabel.setBackground(new Color(40, 40, 50));
            add(titleLabel, BorderLayout.NORTH);
            
            // Summary content
            JTextArea summaryArea = new JTextArea();
            summaryArea.setEditable(false);
            summaryArea.setFont(new Font("Consolas", Font.PLAIN, 11)); // Monospace font
            summaryArea.setMargin(new Insets(15, 15, 15, 15));
            summaryArea.setBackground(new Color(25, 25, 35)); // Dark background
            summaryArea.setForeground(new Color(255, 182, 193)); // Light pink text
            summaryArea.setCaretColor(new Color(255, 105, 180)); // Pink caret
            
            // Generate summary text (simplified version for GUI)
            String summaryText = generateGUISummary();
            summaryArea.setText(summaryText);
            
            JScrollPane scrollPane = new JScrollPane(summaryArea);
            scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
            scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
            scrollPane.getViewport().setBackground(new Color(25, 25, 35));
            scrollPane.setBorder(BorderFactory.createLineBorder(new Color(255, 105, 180), 1));
            
            add(scrollPane, BorderLayout.CENTER);
            
            // Add refresh button
            JPanel buttonPanel = new JPanel(new FlowLayout());
            buttonPanel.setBackground(new Color(30, 30, 40));
            JButton refreshButton = new JButton("Refresh Summary");
            refreshButton.setBackground(new Color(255, 105, 180));
            refreshButton.setForeground(Color.WHITE);
            refreshButton.setBorder(BorderFactory.createLineBorder(new Color(255, 20, 147), 2));
            refreshButton.setFont(new Font("Arial", Font.BOLD, 10));
            refreshButton.setFocusPainted(false);
            refreshButton.addActionListener(e -> {
                summaryArea.setText(generateGUISummary());
            });
            buttonPanel.add(refreshButton);
            add(buttonPanel, BorderLayout.SOUTH);
        }
        
        private String generateGUISummary() {
            StringBuilder summary = new StringBuilder();
            
            summary.append("USER: ").append(targetUser).append("\n");
            summary.append("==========================================\n\n");
            
            if (recommendations == null || recommendations.isEmpty()) {
                summary.append("No recommendations found.\n");
                summary.append("You may have already discovered all\n");
                summary.append("available songs in your network!");
                return summary.toString();
            }
            
            // Basic statistics
            summary.append("STATISTICS:\n");
            summary.append("• Total Recommendations: ").append(recommendations.size()).append("\n");
            
            // Calculate average score
            double avgScore = recommendations.stream()
                .mapToDouble(Recommendation::getScore)
                .average()
                .orElse(0.0);
            summary.append("• Average Score: ").append(String.format("%.3f", avgScore)).append("\n\n");
            
            // Top 5 songs
            summary.append("TOP RECOMMENDED SONGS:\n");
            summary.append("─────────────────────────\n");
            for (int i = 0; i < Math.min(5, recommendations.size()); i++) {
                Recommendation rec = recommendations.get(i);
                Node songNode = graph.getNode(rec.getSongId());
                String songTitle = (songNode != null) ? 
                    songNode.getMetadata().getOrDefault("title", rec.getSongId()) : rec.getSongId();
                
                summary.append(String.format("%d. %s\n", i + 1, songTitle));
                summary.append(String.format("   Score: %.3f | Path: %d steps\n", 
                    rec.getScore(), rec.getPathLength()));
                if (i < 4 && i < recommendations.size() - 1) {
                    summary.append("\n");
                }
            }
            
            // Artists discovered
            Set<String> artists = new HashSet<>();
            for (Recommendation rec : recommendations) {
                for (String nodeId : rec.getPath()) {
                    Node node = graph.getNode(nodeId);
                    if (node != null && "ARTIST".equals(node.getNodeType())) {
                        artists.add(nodeId);
                    }
                }
            }
            
            if (!artists.isEmpty()) {
                summary.append("\n\nNEW ARTISTS DISCOVERED:\n");
                summary.append("─────────────────────────\n");
                int count = 0;
                for (String artistId : artists) {
                    if (count >= 5) break;
                    Node artistNode = graph.getNode(artistId);
                    String artistName = (artistNode != null) ? 
                        artistNode.getMetadata().getOrDefault("name", artistId) : artistId;
                    summary.append("• ").append(artistName).append("\n");
                    count++;
                }
                if (artists.size() > 5) {
                    summary.append("... and ").append(artists.size() - 5).append(" more");
                }
            }
            
            // Friend connections
            Map<String, Integer> friendConnections = new HashMap<>();
            for (Recommendation rec : recommendations) {
                for (String nodeId : rec.getPath()) {
                    Node node = graph.getNode(nodeId);
                    if (node != null && "USER".equals(node.getNodeType()) && 
                        !nodeId.equals(targetUser)) {
                        friendConnections.put(nodeId, friendConnections.getOrDefault(nodeId, 0) + 1);
                    }
                }
            }
            
            if (!friendConnections.isEmpty()) {
                summary.append("\n\nFRIEND CONNECTIONS:\n");
                summary.append("─────────────────────────\n");
                for (Map.Entry<String, Integer> entry : friendConnections.entrySet()) {
                    Node friendNode = graph.getNode(entry.getKey());
                    String friendName = (friendNode != null) ? 
                        friendNode.getMetadata().getOrDefault("name", entry.getKey()) : entry.getKey();
                    summary.append("• ").append(friendName)
                           .append(": ").append(entry.getValue()).append(" paths\n");
                }
            }
            
            return summary.toString();
        }
    }
}
