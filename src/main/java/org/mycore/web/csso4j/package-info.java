/**
 * Java wrapper for CSSO (CSS Optimizer) using GraalVM JavaScript engine.
 * 
 * <p>This package provides a Java API to minify CSS using the CSSO library,
 * which is originally written in JavaScript. The integration is achieved through
 * GraalVM's polyglot capabilities, allowing JavaScript code to run within the JVM.</p>
 * 
 * <h2>Main Classes</h2>
 * <ul>
 *   <li>{@link org.mycore.web.csso4j.CssMinifier} - Main facade for CSS minification</li>
 *   <li>{@link org.mycore.web.csso4j.MinifyOptions} - Configuration options record</li>
 *   <li>{@link org.mycore.web.csso4j.MinifyResult} - Result containing minified CSS and optional source map</li>
 *   <li>{@link org.mycore.web.csso4j.CssMinificationException} - Exception for minification errors</li>
 * </ul>
 * 
 * <h2>Usage Example</h2>
 * <pre>{@code
 * // Basic minification with defaults
 * String css = ".test { color: #ff0000; margin: 10px 20px; }";
 * MinifyResult result = CssMinifier.minify(css);
 * System.out.println(result.css()); // ".test{color:red;margin:10px 20px}"
 * 
 * // With custom options
 * MinifyOptions options = new MinifyOptions(
 *     true,           // restructure
 *     true,           // sourceMap
 *     "styles.css",   // filename
 *     false,          // debug
 *     false,          // forceMediaMerge
 *     "exclamation",  // comments
 *     false,          // cloneAst
 *     null            // usageData
 * );
 * MinifyResult result = CssMinifier.minify(css, options);
 * 
 * // Minify CSS declarations only (e.g., from style attribute)
 * String declarations = "color: red; font-weight: bold;";
 * MinifyResult blockResult = CssMinifier.minifyBlock(declarations);
 * }</pre>
 * 
 * <h2>Thread Safety</h2>
 * <p>All public methods are thread-safe and can be used concurrently from multiple threads.</p>
 * 
 * <h2>Requirements</h2>
 * <ul>
 *   <li>Java 17 or higher (for Records support)</li>
 *   <li>GraalVM JavaScript engine on the classpath</li>
 * </ul>
 * 
 * @since 5.0.5
 */
package org.mycore.web.csso4j;
