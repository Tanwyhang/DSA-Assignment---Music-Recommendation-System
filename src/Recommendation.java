package src;
import java.util.*;

/**
 * Recommendation class to store recommendation results
 * Contains song information, score, and traversal path
 */
public class Recommendation {
    private final String songId;
    private final double score;
    private final List<String> path;
    private final int pathLength;
    
    public Recommendation(String songId, double score, List<String> path, int pathLength) {
        this.songId = songId;
        this.score = score;
        this.path = new ArrayList<>(path);
        this.pathLength = pathLength;
    }
    
    // Getters
    public String getSongId() { return songId; }
    public double getScore() { return score; }
    public List<String> getPath() { return path; }
    public int getPathLength() { return pathLength; }
    
    @Override
    public String toString() {
        return String.format("Song: %s, Score: %.4f, Path Length: %d", 
                           songId, score, pathLength);
    }
}
