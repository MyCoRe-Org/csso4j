package org.mycore.web.csso4j;

import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.PolyglotException;
import org.graalvm.polyglot.Value;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Main facade for CSS minification using CSSO through JavaScript engine.
 *
 * <h3>Thread-Safety</h3>
 *
 * It is safe to use a context instance from a single thread. It is also safe to use it with multiple threads if they
 * do not access the context at the same time.
 * As JavaScript does not support multi-threading, any instance must be synchronized.
 */
public final class CssMinifier implements AutoCloseable {

    private static final String CSSO_JS_RESOURCE = "/org/mycore/web/csso4j/csso.js";
    private static volatile String cssoScript;
    private static final Object SCRIPT_LOAD_LOCK = new Object();

    private final Context context;

    public CssMinifier() {
        this.context = createJsContext();// Utility class
    }

    /**
     * Creates a new JavaScript context for the current thread.
     */
    private static Context createJsContext() {
        try {
            // Create GraalVM JavaScript context with minimal permissions
            Context context = Context.newBuilder("js")
                .allowHostAccess(org.graalvm.polyglot.HostAccess.NONE)
                .allowCreateThread(false)
                .allowNativeAccess(false)
                .allowCreateProcess(false)
                .allowHostClassLookup(className -> false)
                .build();

            // Load and evaluate CSSO JavaScript
            String script = getCssoScript();
            context.eval("js", script);

            return context;

        } catch (Exception e) {
            throw new CssMinificationException("Failed to initialize CSSO JavaScript engine", e);
        }
    }

    /**
     * Gets the CSSO object from the current thread's context.
     */
    private Value getCssoObject() {
        Value cssoObject = context.getBindings("js").getMember("csso");
        if (cssoObject == null || cssoObject.isNull()) {
            throw new CssMinificationException("CSSO object not found in JavaScript context");
        }
        return cssoObject;
    }

    /**
     * Minifies CSS using default CSSO options.
     *
     * @param css the CSS string to minify
     * @return MinifyResult containing minified CSS
     * @throws CssMinificationException if minification fails
     */
    public MinifyResult minify(String css) {
        return minify(css, MinifyOptions.defaults());
    }

    /**
     * Minifies CSS using specified options.
     *
     * @param css     the CSS string to minify
     * @param options the minification options
     * @return MinifyResult containing minified CSS and optional source map
     * @throws CssMinificationException if minification fails
     */
    public MinifyResult minify(String css, MinifyOptions options) {
        if (css == null) {
            throw new IllegalArgumentException("CSS input cannot be null");
        }
        if (options == null) {
            options = MinifyOptions.defaults();
        }

        return doMinify(css, options, false);
    }

    /**
     * Minifies CSS declaration block (e.g., from style attribute) using default options.
     *
     * @param declarations the CSS declarations to minify
     * @return MinifyResult containing minified declarations
     * @throws CssMinificationException if minification fails
     */
    public MinifyResult minifyBlock(String declarations) {
        return minifyBlock(declarations, MinifyOptions.defaults());
    }

    /**
     * Minifies CSS declaration block using specified options.
     *
     * @param declarations the CSS declarations to minify
     * @param options      the minification options
     * @return MinifyResult containing minified declarations and optional source map
     * @throws CssMinificationException if minification fails
     */
    public MinifyResult minifyBlock(String declarations, MinifyOptions options) {
        if (declarations == null) {
            throw new IllegalArgumentException("CSS declarations cannot be null");
        }
        if (options == null) {
            options = MinifyOptions.defaults();
        }

        return doMinify(declarations, options, true);
    }

    /**
     * Internal method that performs the actual minification.
     */
    private MinifyResult doMinify(String css, MinifyOptions options, boolean isBlock) {
        try {
            Value cssoObject = getCssoObject();

            // Build JavaScript options object
            Value jsOptions = buildJsOptions(options);

            // Call appropriate CSSO method
            Value result;
            if (isBlock) {
                result = cssoObject.getMember("minifyBlock").execute(css, jsOptions);
            } else {
                result = cssoObject.getMember("minify").execute(css, jsOptions);
            }

            // Extract results
            String minifiedCss = result.getMember("css").asString();
            String sourceMap = null;

            if (options.sourceMap()) {
                Value mapValue = result.getMember("map");
                if (mapValue != null && !mapValue.isNull()) {
                    // Convert source map to JSON string
                    sourceMap = mapValue.invokeMember("toString").asString();
                }
            }

            return new MinifyResult(minifiedCss, sourceMap);

        } catch (PolyglotException e) {
            throw new CssMinificationException("CSSO minification failed: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new CssMinificationException("Unexpected error during minification", e);
        }
    }

    /**
     * Builds a JavaScript options object from MinifyOptions.
     */
    private Value buildJsOptions(MinifyOptions options) {
        try {
            // Create a JavaScript object with the options
            StringBuilder optionsJs = new StringBuilder();
            optionsJs.append("({");
            optionsJs.append("restructure: ").append(options.restructure()).append(",");
            optionsJs.append("sourceMap: ").append(options.sourceMap()).append(",");
            optionsJs.append("filename: ").append(escapeJsString(options.filename())).append(",");
            optionsJs.append("debug: ").append(options.debug()).append(",");
            optionsJs.append("forceMediaMerge: ").append(options.forceMediaMerge()).append(",");
            optionsJs.append("clone: ").append(options.cloneAst()).append(",");

            // Handle comments option
            MinifyOptions.CommentHandling comments = options.comments();
            optionsJs.append("comments: ").append(escapeJsString(comments.getValue()));

            // Add usage data if present
            if (options.usageData() != null) {
                optionsJs.append(",usage: ").append(options.usageData().toString());
            }

            optionsJs.append("})");

            return context.eval("js", optionsJs.toString());

        } catch (Exception e) {
            throw new CssMinificationException("Failed to build JavaScript options", e);
        }
    }

    /**
     * Escapes a string for safe inclusion in JavaScript code.
     */
    private static String escapeJsString(String str) {
        if (str == null) {
            return "null";
        }
        return "\"" + str.replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t") + "\"";
    }

    /**
     * Loads the CSSO JavaScript script (cached).
     */
    private static String getCssoScript() {
        if (cssoScript == null) {
            synchronized (SCRIPT_LOAD_LOCK) {
                if (cssoScript == null) {
                    try {
                        cssoScript = loadCssoScript();
                    } catch (IOException e) {
                        throw new CssMinificationException("Failed to load CSSO script", e);
                    }
                }
            }
        }
        return cssoScript;
    }

    /**
     * Loads the CSSO JavaScript from the classpath.
     */
    private static String loadCssoScript() throws IOException {
        try (InputStream is = CssMinifier.class.getResourceAsStream(CSSO_JS_RESOURCE)) {
            if (is == null) {
                throw new CssMinificationException("CSSO JavaScript resource not found: " + CSSO_JS_RESOURCE);
            }
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Override
    public void close() throws Exception {
        this.context.close();
    }
}
