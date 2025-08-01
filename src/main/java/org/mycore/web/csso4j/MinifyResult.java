package org.mycore.web.csso4j;

/**
 * Result of CSS minification containing the minified CSS and optional source map.
 * 
 * @param css the minified CSS string
 * @param sourceMap the source map as JSON string, or null if not requested
 */
public record MinifyResult(
    String css,
    String sourceMap
) {
    
    /**
     * Creates a MinifyResult with only CSS content (no source map).
     * 
     * @param css the minified CSS
     * @return MinifyResult with null source map
     */
    public static MinifyResult of(String css) {
        return new MinifyResult(css, null);
    }
    
    /**
     * Creates a MinifyResult with CSS and source map.
     * 
     * @param css the minified CSS
     * @param sourceMap the source map as JSON string
     * @return MinifyResult with both CSS and source map
     */
    public static MinifyResult of(String css, String sourceMap) {
        return new MinifyResult(css, sourceMap);
    }
    
    /**
     * Checks if this result contains a source map.
     * 
     * @return true if source map is present and non-empty
     */
    public boolean hasSourceMap() {
        return sourceMap != null && !sourceMap.isBlank();
    }
}
