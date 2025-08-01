package org.mycore.web.csso4j;

/**
 * Configuration options for CSS minification using CSSO.
 * This record provides access to all CSSO configuration parameters.
 * 
 * @param restructure Enable/disable structural optimizations (default: true)
 * @param sourceMap Generate source map (default: false)
 * @param filename Input filename for source map (default: "&lt;unknown&gt;")
 * @param debug Enable CSSO debug mode (default: false)
 * @param forceMediaMerge Aggressively merge @media rules (default: false)
 * @param comments Control comment handling: "exclamation", "first-exclamation", or "false" (default: "exclamation")
 * @param cloneAst Clone AST before processing (default: false)
 * @param usageData Usage data for more aggressive optimizations (default: null)
 */
public record MinifyOptions(
    boolean restructure,
    boolean sourceMap,
    String filename,
    boolean debug,
    boolean forceMediaMerge,
    CommentHandling comments,
    boolean cloneAst,
    Object usageData
) {
    //validate the filename is not null or empty
    public MinifyOptions {
        if (filename == null || filename.isBlank()) {
            throw new IllegalArgumentException("Filename must not be null or empty");
        }
    }

    public enum CommentHandling {
        EXCLAMATION("exclamation"),
        FIRST_EXCLAMATION("first-exclamation"),
        FALSE("false");

        private final String value;

        CommentHandling(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }
    
    /**
     * Creates MinifyOptions with CSSO default values.
     * 
     * @return MinifyOptions with default configuration
     */
    public static MinifyOptions defaults() {
        return new MinifyOptions(
            true,               // restructure
            false,                        // sourceMap
            "<unknown>",                  // filename
            false,                        // debug
            false,                        // forceMediaMerge
            CommentHandling.EXCLAMATION,  // comments
            false,                        // cloneAst
            null                          // usageData
        );
    }
    
    /**
     * Creates MinifyOptions with minimal optimization for faster processing.
     * 
     * @return MinifyOptions with restructuring disabled
     */
    public static MinifyOptions minimal() {
        return new MinifyOptions(
            false,       // restructure
            false,                 // sourceMap
            "<unknown>",           // filename
            false,                 // debug
            false,                 // forceMediaMerge
            CommentHandling.FALSE, // comments - remove all
            false,                 // cloneAst
            null                   // usageData
        );
    }
    
    /**
     * Creates MinifyOptions with source map generation enabled.
     * 
     * @param filename the filename to reference in the source map
     * @return MinifyOptions with source map enabled
     */
    public static MinifyOptions withSourceMap(String filename) {
        return new MinifyOptions(
            true,              // restructure
            true,                        // sourceMap
            filename,                    // filename
            false,                       // debug
            false,                       // forceMediaMerge
            CommentHandling.EXCLAMATION, // comments
            false,                       // cloneAst
            null                         // usageData
        );
    }
}
