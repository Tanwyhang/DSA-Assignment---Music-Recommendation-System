package src;

/**
 * String utility class for formatting and beautifying text output
 * Handles ANSI color codes and provides consistent box formatting
 */
public class StringUtils {
    private static final String BLUE = "\u001B[34m";
    private static final String RED = "\u001B[31m";
    private static final String RESET = "\u001B[0m";
    private static final char HORIZONTAL = '─';
    private static final char VERTICAL = '│';
    private static final char TOP_LEFT = '┌';
    private static final char TOP_RIGHT = '┐';
    private static final char BOTTOM_LEFT = '└';
    private static final char BOTTOM_RIGHT = '┘';

    
    // Fixed width for all boxes
    private static final int FIXED_WIDTH = 76;
    private static final int PADDING = 2;
    
    public enum BorderColor {
        BLUE, RED
    }

    public static String beautify(String input) {
        return beautify(input, BorderColor.BLUE);
    }
    
    public static String beautify(String input, BorderColor color) {
        if (input == null || input.isEmpty()) {
            return createEmptyBox(color);
        }
        
        String colorCode = switch (color) {
            case RED -> RED;
            case BLUE -> BLUE;
        };
        
        // Process input and wrap long lines
        String[] lines = input.split("\n");
        java.util.List<String> wrappedLines = new java.util.ArrayList<>();
        
        for (String line : lines) {
            wrappedLines.addAll(wrapText(line, FIXED_WIDTH - (PADDING * 2)));
        }
        
        StringBuilder result = new StringBuilder();
        
        // Top border
        result.append(colorCode).append(TOP_LEFT).append(RESET)
              .append(repeatChar(HORIZONTAL, FIXED_WIDTH))
              .append(colorCode).append(TOP_RIGHT).append(RESET).append("\n");
        
        // Content with padding
        for (String line : wrappedLines) {
            int visibleLength = getVisibleLength(line);
            int contentWidth = FIXED_WIDTH - (PADDING * 2); // Total content area
            int rightPadding = contentWidth - visibleLength; // Space needed on right
            
            result.append(colorCode).append(VERTICAL).append(RESET)
                  .append(" ".repeat(PADDING))
                  .append(line)
                  .append(" ".repeat(Math.max(0, rightPadding)))
                  .append(" ".repeat(PADDING))
                  .append(colorCode).append(VERTICAL).append(RESET)
                  .append("\n");
        }
        
        // Bottom border
        result.append(colorCode).append(BOTTOM_LEFT).append(RESET)
              .append(repeatChar(HORIZONTAL, FIXED_WIDTH))
              .append(colorCode).append(BOTTOM_RIGHT).append(RESET);
        
        return result.toString();
    }
    
    /**
     * Create an empty box with just borders
     */
    private static String createEmptyBox(BorderColor color) {
        String colorCode = switch (color) {
            case RED -> RED;
            case BLUE -> BLUE;
        };
        
        StringBuilder result = new StringBuilder();
        
        // Top border
        result.append(colorCode).append(TOP_LEFT).append(RESET)
              .append(repeatChar(HORIZONTAL, FIXED_WIDTH))
              .append(colorCode).append(TOP_RIGHT).append(RESET).append("\n");
        
        // Empty content line
        result.append(colorCode).append(VERTICAL).append(RESET)
              .append(" ".repeat(FIXED_WIDTH))
              .append(colorCode).append(VERTICAL).append(RESET).append("\n");
        
        // Bottom border
        result.append(colorCode).append(BOTTOM_LEFT).append(RESET)
              .append(repeatChar(HORIZONTAL, FIXED_WIDTH))
              .append(colorCode).append(BOTTOM_RIGHT).append(RESET);
        
        return result.toString();
    }
    
    /**
     * Wrap text to fit within specified width, accounting for ANSI codes
     * @param text The text to wrap
     * @param width Maximum width per line (excluding ANSI codes)
     * @return List of wrapped lines
     */
    private static java.util.List<String> wrapText(String text, int width) {
        java.util.List<String> lines = new java.util.ArrayList<>();
        
        if (text == null || text.isEmpty()) {
            lines.add("");
            return lines;
        }
        
        // Handle text with ANSI codes
        String[] words = text.split("\\s+");
        StringBuilder currentLine = new StringBuilder();
        int currentVisibleLength = 0;
        
        for (String word : words) {
            int wordVisibleLength = getVisibleLength(word);
            
            // Check if adding this word would exceed the width
            if (currentVisibleLength > 0 && currentVisibleLength + 1 + wordVisibleLength > width) {
                // Start a new line
                lines.add(currentLine.toString());
                currentLine = new StringBuilder(word);
                currentVisibleLength = wordVisibleLength;
            } else {
                // Add word to current line
                if (currentVisibleLength > 0) {
                    currentLine.append(" ");
                    currentVisibleLength++;
                }
                currentLine.append(word);
                currentVisibleLength += wordVisibleLength;
            }
            
            // Handle very long words that exceed width
            if (wordVisibleLength > width) {
                // Split the word itself
                if (currentLine.length() > 0) {
                    lines.add(currentLine.toString());
                }
                lines.addAll(splitLongWord(word, width));
                currentLine = new StringBuilder();
                currentVisibleLength = 0;
            }
        }
        
        // Add the last line if it has content
        if (currentLine.length() > 0) {
            lines.add(currentLine.toString());
        }
        
        // Ensure at least one line
        if (lines.isEmpty()) {
            lines.add("");
        }
        
        return lines;
    }
    
    /**
     * Split a very long word that exceeds the width limit
     * @param word The word to split
     * @param width Maximum width per line
     * @return List of word fragments
     */
    private static java.util.List<String> splitLongWord(String word, int width) {
        java.util.List<String> parts = new java.util.ArrayList<>();
        
        StringBuilder currentPart = new StringBuilder();
        int currentVisibleLength = 0;
        
        for (int i = 0; i < word.length(); ) {
            // Check for ANSI escape sequence
            if (word.charAt(i) == '\u001B') {
                // Find the end of the ANSI sequence
                int j = i;
                while (j < word.length() && word.charAt(j) != 'm') {
                    j++;
                }
                if (j < word.length()) {
                    j++; // Include the 'm'
                }
                
                // Add the entire ANSI sequence without counting towards visible length
                String ansiCode = word.substring(i, j);
                currentPart.append(ansiCode);
                i = j;
            } else {
                // Regular character
                if (currentVisibleLength >= width) {
                    parts.add(currentPart.toString());
                    currentPart = new StringBuilder();
                    currentVisibleLength = 0;
                }
                currentPart.append(word.charAt(i));
                currentVisibleLength++;
                i++;
            }
        }
        
        if (currentPart.length() > 0) {
            parts.add(currentPart.toString());
        }
        
        return parts;
    }
    
    /**
     * Calculate the visible length of a string, excluding ANSI color codes
     * @param str The string to measure
     * @return The visible character count
     */
    private static int getVisibleLength(String str) {
        if (str == null) return 0;
        
        // Remove all ANSI escape sequences
        String withoutAnsi = str.replaceAll("\u001B\\[[0-9;]*m", "");
        return withoutAnsi.length();
    }
    
    /**
     * Repeat a character count times
     * @param c The character to repeat
     * @param count Number of times to repeat
     * @return The repeated character string
     */
    private static String repeatChar(char c, int count) {
        return String.valueOf(c).repeat(count);
    }
}
