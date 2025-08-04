package src;
import java.util.*;

/**
 * RecommendationEngine class that handles the BFS traversal and recommendation logic
 * Generates music recommendations based on graph traversal
 */
public class RecommendationEngine {
    
    /**
     * Generate music recommendations using BFS traversal
     * @param targetUserId The user for whom to generate recommendations
     * @param maxDepth Maximum traversal depth
     * @param graph The music graph
     * @param userHistory Set of songs already listened to by the user
     * @return List of ranked recommendations
     */
    public static List<Recommendation> generateRecommendations(
            String targetUserId, int maxDepth, Graph graph, Set<String> userHistory) {
        
        List<Recommendation> recommendations = new ArrayList<>();
        Queue<BFSState> queue = new LinkedList<>();
        
        // Start BFS from target user
        BFSState initialState = new BFSState(targetUserId, 0, 
                                           Arrays.asList(targetUserId), 1.0);
        queue.offer(initialState);
        
        // BFS traversal with depth limit
        while (!queue.isEmpty()) {
            BFSState currentState = queue.poll();
            String currentNode = currentState.getNodeId();
            int currentDepth = currentState.getDepth();
            List<String> currentPath = currentState.getPath();
            double currentScore = currentState.getAccumulatedScore();
            
            // Check if we've reached maximum depth
            if (currentDepth >= maxDepth) {
                continue;
            }
            
            // Explore neighbors
            List<Neighbor> neighbors = graph.getNeighbors(currentNode);
            for (Neighbor neighbor : neighbors) {
                String neighborId = neighbor.getNodeId();
                double edgeWeight = neighbor.getWeight();
                
                // Calculate new path and score
                List<String> newPath = new ArrayList<>(currentPath);
                newPath.add(neighborId);
                // Fix: Use weighted decay instead of multiplication to prevent exponential growth
                double newScore = currentScore * (edgeWeight / 10.0); // Normalize and decay
                int newDepth = currentDepth + 1;
                
                // Check if neighbor is a song and not already listened to
                Node neighborNode = graph.getNode(neighborId);
                if (neighborNode != null && "SONG".equals(neighborNode.getNodeType())) {
                    if (!userHistory.contains(neighborId)) {
                        // Create recommendation
                        Recommendation rec = new Recommendation(neighborId, newScore, 
                                                              newPath, newDepth);
                        recommendations.add(rec);
                    }
                }
                
                // Continue traversal if within depth limit and not visited in this path
                if (newDepth < maxDepth && !currentPath.contains(neighborId)) {
                    BFSState newState = new BFSState(neighborId, newDepth, newPath, newScore);
                    queue.offer(newState);
                }
            }
        }
        
        // Rank and filter recommendations
        return rankRecommendations(recommendations);
    }
    
    /**
     * Rank recommendations by score and path length
     * @param recommendations List of raw recommendations
     * @return Sorted and filtered recommendations
     */
    public static List<Recommendation> rankRecommendations(List<Recommendation> recommendations) {
        // Remove duplicate recommendations (same song, different paths)
        Map<String, Recommendation> uniqueRecommendations = new HashMap<>();
        
        for (Recommendation rec : recommendations) {
            String songId = rec.getSongId();
            if (!uniqueRecommendations.containsKey(songId)) {
                uniqueRecommendations.put(songId, rec);
            } else {
                Recommendation existingRec = uniqueRecommendations.get(songId);
                // Choose recommendation with higher score, or shorter path if scores are equal
                if (rec.getScore() > existingRec.getScore() || 
                    (Math.abs(rec.getScore() - existingRec.getScore()) < 0.0001 && 
                     rec.getPathLength() < existingRec.getPathLength())) {
                    uniqueRecommendations.put(songId, rec);
                }
            }
        }
        
        // Convert to list and sort
        List<Recommendation> finalRecommendations = new ArrayList<>(uniqueRecommendations.values());
        
        // Sort by score (descending), then by path length (ascending)
        finalRecommendations.sort((r1, r2) -> {
            int scoreCompare = Double.compare(r2.getScore(), r1.getScore());
            if (scoreCompare != 0) {
                return scoreCompare;
            }
            return Integer.compare(r1.getPathLength(), r2.getPathLength());
        });
        
        return finalRecommendations;
    }
    
    /**
     * Filter user history to get songs already listened to
     * @param userId The user ID
     * @param graph The music graph
     * @return Set of song IDs the user has listened to
     */
    public static Set<String> filterUserHistory(String userId, Graph graph) {
        Set<String> listenedSongs = new HashSet<>();
        
        // Get all songs the user has listened to
        List<Neighbor> neighbors = graph.getNeighbors(userId);
        for (Neighbor neighbor : neighbors) {
            String neighborId = neighbor.getNodeId();
            String edgeType = neighbor.getEdgeType();
            
            if ("LISTENS_TO".equals(edgeType)) {
                Node neighborNode = graph.getNode(neighborId);
                if (neighborNode != null && "SONG".equals(neighborNode.getNodeType())) {
                    listenedSongs.add(neighborId);
                }
            }
        }
        
        return listenedSongs;
    }
}
