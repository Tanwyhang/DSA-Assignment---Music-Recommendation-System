package src;
import java.util.*;

/**
 * OutputFormatter class for formatting recommendation results
 * Handles display and presentation of recommendations with beautified summaries
 */
public class OutputFormatter {
    
    /**
     * Format output for display
     * @param recommendations List of recommendations
     * @return Formatted string output
     */
    public static String formatOutput(List<Recommendation> recommendations) {
        StringBuilder result = new StringBuilder();
        result.append("MUSIC RECOMMENDATIONS\n");
        result.append("====================\n\n");
        
        for (int i = 0; i < recommendations.size(); i++) {
            Recommendation rec = recommendations.get(i);
            int rank = i + 1;
            
            result.append("Rank ").append(rank).append(": ").append(rec.getSongId()).append("\n");
            result.append("  Score: ").append(String.format("%.6f", rec.getScore())).append("\n");
            result.append("  Path Length: ").append(rec.getPathLength()).append("\n");
            result.append("  Traversal Path: ");
            
            List<String> path = rec.getPath();
            for (int j = 0; j < path.size(); j++) {
                result.append(path.get(j));
                if (j < path.size() - 1) {
                    result.append(" -> ");
                }
            }
            
            result.append("\n\n");
        }
        
        return result.toString();
    }
    
    /**
     * Generate beautified recommendation summary
     * @param targetUser The user receiving recommendations
     * @param recommendations List of recommendations
     * @param graph The music graph
     * @return Beautified summary string
     */
    public static String generateRecommendationSummary(String targetUser, 
                                                     List<Recommendation> recommendations, 
                                                     Graph graph) {
        StringBuilder result = new StringBuilder();
        
        // Summary header
        String headerText = "RECOMMENDATION SUMMARY FOR: " + targetUser;
        result.append(StringUtils.beautify(headerText, StringUtils.BorderColor.BLUE));
        result.append("\n\n");
        
        if (recommendations.isEmpty()) {
            String noRecText = "No new recommendations found.\nYou may have already discovered all available songs in your network!";
            result.append(StringUtils.beautify(noRecText, StringUtils.BorderColor.RED));
            return result.toString();
        }
        
        // Categorize recommendations
        RecommendationSummary summary = categorizeRecommendations(recommendations, graph);
        
        // Songs Summary
        if (!summary.recommendedSongs.isEmpty()) {
            StringBuilder songText = new StringBuilder();
            songText.append("RECOMMENDED SONGS (").append(summary.recommendedSongs.size()).append(" total)\n");
            songText.append("--------------------------------\n");
            
            int count = 0;
            for (SongInfo song : summary.recommendedSongs) {
                if (count >= 5) break; // Show top 5
                songText.append((count + 1)).append(". ").append(song.title);
                if (!song.title.equals(song.id)) {
                    songText.append(" (").append(song.id).append(")");
                }
                songText.append("\n   Score: ").append(String.format("%.3f", song.score));
                songText.append(" | Path Length: ").append(song.pathLength).append("\n");
                count++;
            }
            
            if (summary.recommendedSongs.size() > 5) {
                songText.append("... and ").append(summary.recommendedSongs.size() - 5).append(" more songs");
            }
            
            result.append(StringUtils.beautify(songText.toString(), StringUtils.BorderColor.BLUE));
            result.append("\n\n");
        }
        
        // Artists Summary
        if (!summary.discoveredArtists.isEmpty()) {
            StringBuilder artistText = new StringBuilder();
            artistText.append("NEW ARTISTS TO EXPLORE (").append(summary.discoveredArtists.size()).append(" total)\n");
            artistText.append("----------------------------------\n");
            
            int count = 0;
            for (String artist : summary.discoveredArtists) {
                if (count >= 5) break; // Show top 5
                Node artistNode = graph.getNode(artist);
                String artistName = (artistNode != null) ? 
                    artistNode.getMetadata().getOrDefault("name", artist) : artist;
                artistText.append("• ").append(artistName);
                if (!artistName.equals(artist)) {
                    artistText.append(" (").append(artist).append(")");
                }
                artistText.append("\n");
                count++;
            }
            
            if (summary.discoveredArtists.size() > 5) {
                artistText.append("... and ").append(summary.discoveredArtists.size() - 5).append(" more artists");
            }
            
            result.append(StringUtils.beautify(artistText.toString(), StringUtils.BorderColor.BLUE));
            result.append("\n\n");
        }
        
        // Friend Connections Summary
        if (!summary.friendConnections.isEmpty()) {
            StringBuilder friendText = new StringBuilder();
            friendText.append("DISCOVERED THROUGH FRIENDS\n");
            friendText.append("---------------------------\n");
            
            for (Map.Entry<String, Integer> entry : summary.friendConnections.entrySet()) {
                String friendId = entry.getKey();
                int songCount = entry.getValue();
                Node friendNode = graph.getNode(friendId);
                String friendName = (friendNode != null) ? 
                    friendNode.getMetadata().getOrDefault("name", friendId) : friendId;
                
                friendText.append("• ").append(friendName);
                if (!friendName.equals(friendId)) {
                    friendText.append(" (").append(friendId).append(")");
                }
                friendText.append(": ").append(songCount).append(" songs\n");
            }
            
            result.append(StringUtils.beautify(friendText.toString(), StringUtils.BorderColor.BLUE));
            result.append("\n\n");
        }
        
        // Algorithm Performance Summary
        StringBuilder perfText = new StringBuilder();
        perfText.append("DISCOVERY STATISTICS\n");
        perfText.append("--------------------\n");
        perfText.append("Total Recommendations: ").append(recommendations.size()).append("\n");
        perfText.append("Unique Artists Found: ").append(summary.discoveredArtists.size()).append("\n");
        perfText.append("Friend Connections Used: ").append(summary.friendConnections.size()).append("\n");
        perfText.append("Average Recommendation Score: ").append(String.format("%.3f", summary.averageScore)).append("\n");
        perfText.append("Shortest Path Length: ").append(summary.minPathLength).append("\n");
        perfText.append("Longest Path Length: ").append(summary.maxPathLength);
        
        result.append(StringUtils.beautify(perfText.toString(), StringUtils.BorderColor.RED));
        
        return result.toString();
    }
    
    /**
     * Categorize recommendations into different types
     */
    private static RecommendationSummary categorizeRecommendations(List<Recommendation> recommendations, Graph graph) {
        RecommendationSummary summary = new RecommendationSummary();
        
        Set<String> artists = new HashSet<>();
        Map<String, Integer> friendMap = new HashMap<>();
        double totalScore = 0;
        int minPath = Integer.MAX_VALUE;
        int maxPath = 0;
        
        for (Recommendation rec : recommendations) {
            // Process song info
            Node songNode = graph.getNode(rec.getSongId());
            String songTitle = (songNode != null) ? 
                songNode.getMetadata().getOrDefault("title", rec.getSongId()) : rec.getSongId();
            
            SongInfo songInfo = new SongInfo();
            songInfo.id = rec.getSongId();
            songInfo.title = songTitle;
            songInfo.score = rec.getScore();
            songInfo.pathLength = rec.getPathLength();
            summary.recommendedSongs.add(songInfo);
            
            // Track artists through path
            for (String nodeId : rec.getPath()) {
                Node node = graph.getNode(nodeId);
                if (node != null) {
                    if ("ARTIST".equals(node.getNodeType())) {
                        artists.add(nodeId);
                    } else if ("USER".equals(node.getNodeType()) && !nodeId.equals(rec.getPath().get(0))) {
                        // This is a friend in the path (not the target user)
                        friendMap.put(nodeId, friendMap.getOrDefault(nodeId, 0) + 1);
                    }
                }
            }
            
            // Track statistics
            totalScore += rec.getScore();
            minPath = Math.min(minPath, rec.getPathLength());
            maxPath = Math.max(maxPath, rec.getPathLength());
        }
        
        summary.discoveredArtists.addAll(artists);
        summary.friendConnections.putAll(friendMap);
        summary.averageScore = recommendations.isEmpty() ? 0 : totalScore / recommendations.size();
        summary.minPathLength = minPath == Integer.MAX_VALUE ? 0 : minPath;
        summary.maxPathLength = maxPath;
        
        return summary;
    }
    
    /**
     * Format analysis information
     * @param graph The music graph
     * @param recommendations List of recommendations
     * @param maxDepth Maximum depth used
     * @param userHistory User's listening history
     * @return Formatted analysis string
     */
    public static String formatAnalysis(Graph graph, List<Recommendation> recommendations, 
                                      int maxDepth, Set<String> userHistory) {
        StringBuilder result = new StringBuilder();
        result.append("ALGORITHM ANALYSIS:\n");
        result.append("- Total nodes in graph: ").append(graph.getNodes().size()).append("\n");
        result.append("- Total recommendations found: ").append(recommendations.size()).append("\n");
        result.append("- Maximum traversal depth: ").append(maxDepth).append("\n");
        result.append("- User already listened to: ").append(userHistory.size()).append(" songs\n");
        
        return result.toString();
    }
    
    /**
     * Helper classes for recommendation categorization
     */
    private static class RecommendationSummary {
        List<SongInfo> recommendedSongs = new ArrayList<>();
        Set<String> discoveredArtists = new HashSet<>();
        Map<String, Integer> friendConnections = new HashMap<>();
        double averageScore = 0;
        int minPathLength = 0;
        int maxPathLength = 0;
    }
    
    private static class SongInfo {
        String id;
        String title;
        double score;
        int pathLength;
    }
}
