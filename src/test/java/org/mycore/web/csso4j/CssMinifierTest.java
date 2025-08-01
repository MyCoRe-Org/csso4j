package org.mycore.web.csso4j;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Comprehensive test suite for CssMinifier based on SRS test cases.
 */
@Execution(ExecutionMode.CONCURRENT)
class CssMinifierTest {

    private CssMinifier minifier;

    @BeforeAll
    static void setup() {
        System.setProperty("polyglot.engine.WarnInterpreterOnly", "false");
    }
    
    @BeforeEach
    void setupMinifier() {
        this.minifier = new CssMinifier();
    }

    @Test
    @DisplayName("Test Case 1: Basic minification with defaults")
    void testBasicMinificationWithDefaults() {
        String input = ".test  { color:  #ff0000; }";
        MinifyResult result = minifier.minify(input);
        
        assertNotNull(result);
        assertEquals(".test{color:red}", result.css());
        assertNull(result.sourceMap());
        assertFalse(result.hasSourceMap());
    }

    @Test
    @DisplayName("Test Case 2a: Restructuring enabled (default)")
    void testRestructuringEnabled() {
        String input = """
            body { margin: 20px 30px; padding: 100px; margin-left: 0; }
            h1   { font: 200 36px/1.5 sans-serif; }
            h1   { color: #ff6600; }
            """;
        
        MinifyOptions options = new MinifyOptions(
            true, false, "<unknown>", false, false, MinifyOptions.CommentHandling.FALSE, false, null
        );
        
        MinifyResult result = minifier.minify(input, options);
        
        assertNotNull(result);
        String minified = result.css();
        
        // With restructuring, h1 rules should be merged and margin optimized
        assertTrue(minified.contains("body{"), "Should contain body rule");
        assertTrue(minified.contains("h1{"), "Should contain h1 rule");
        
        // Should have optimized margin with 4 values
        assertTrue(minified.contains("margin:20px 30px 20px 0") || 
                  minified.contains("margin:20px 30px 20px 0px"), 
                  "Should optimize margin to 4 values");
        
        // Color should be shortened
        assertTrue(minified.contains("#f60"), "Color should be shortened to #f60");
        
        // Should have single h1 rule (merged)
        int h1Count = countOccurrences(minified, "h1{");
        assertEquals(1, h1Count, "Should have only one h1 rule after merging");
    }

    @Test
    @DisplayName("Test Case 2b: Restructuring disabled")
    void testRestructuringDisabled() {
        String input = """
            body { margin: 20px 30px; padding: 100px; margin-left: 0; }
            h1   { font: 200 36px/1.5 sans-serif; }
            h1   { color: #ff6600; }
            """;
        
        MinifyOptions options = new MinifyOptions(
            false, false, "<unknown>", false, false, MinifyOptions.CommentHandling.FALSE, false, null
        );
        
        MinifyResult result = minifier.minify(input, options);
        
        assertNotNull(result);
        String minified = result.css();
        
        // Without restructuring, should preserve structure
        int h1Count = countOccurrences(minified, "h1{");
        assertEquals(2, h1Count, "Should have two separate h1 rules");
        
        // Should still have separate margin-left
        assertTrue(minified.contains("margin-left:0"), "Should preserve separate margin-left");
    }

    @Test
    @DisplayName("Test Case 3a: Comment handling - keep exclamation comments")
    void testKeepExclamationComments() {
        String input = """
            /*! important comment */
            body { color: red; } /* regular comment */
            """;
        
        MinifyOptions options = new MinifyOptions(
            true, false, "<unknown>", false, false, MinifyOptions.CommentHandling.EXCLAMATION, false, null
        );
        
        MinifyResult result = minifier.minify(input, options);
        
        assertNotNull(result);
        String minified = result.css();
        
        assertTrue(minified.contains("important comment"), "Should keep exclamation comment");
        assertFalse(minified.contains("regular comment"), "Should remove regular comment");
    }

    @Test
    @DisplayName("Test Case 3b: Comment handling - remove all comments")
    void testRemoveAllComments() {
        String input = """
            /*! important comment */
            body { color: red; } /* regular comment */
            """;
        
        MinifyOptions options = new MinifyOptions(
            true, false, "<unknown>", false, false, MinifyOptions.CommentHandling.FALSE, false, null
        );
        
        MinifyResult result = minifier.minify(input, options);
        
        assertNotNull(result);
        String minified = result.css();
        
        assertFalse(minified.contains("important comment"), "Should remove exclamation comment");
        assertFalse(minified.contains("regular comment"), "Should remove regular comment");
        assertEquals("body{color:red}", minified);
    }

    @Test
    @DisplayName("Test Case 4: Source map generation")
    void testSourceMapGeneration() {
        String input = "p { margin: 0 10px; }";
        MinifyOptions options = MinifyOptions.withSourceMap("test.css");
        
        MinifyResult result = minifier.minify(input, options);
        
        assertNotNull(result);
        assertEquals("p{margin:0 10px}", result.css());
        assertNotNull(result.sourceMap(), "Source map should be generated");
        assertTrue(result.hasSourceMap(), "Should have source map");
        
        String sourceMap = result.sourceMap();
        assertTrue(sourceMap.contains("\"mappings\""), "Should contain mappings");
        assertTrue(sourceMap.contains("test.css"), "Should reference source filename");
    }

    @Test
    @DisplayName("Test exception handling for JavaScript errors")
    void testJavaScriptErrorHandling() {
        // Test that our exception handling works by passing invalid options to CSSO
        // This should trigger a JavaScript error that gets wrapped
        try {
            // Create an invalid MinifyOptions that might cause issues
            MinifyOptions invalidOptions = new MinifyOptions(
                true, false, "junit.css", false, false, MinifyOptions.CommentHandling.FALSE, false, "invalid-usage-data"
            );
            
            String css = ".test { color: red; }";
            // This might work or might fail, but shouldn't crash the JVM
            MinifyResult result = minifier.minify(css, invalidOptions);
            
            // If it succeeds, that's also fine - CSSO is very tolerant
            assertNotNull(result);
            
        } catch (CssMinificationException e) {
            // This is expected for truly invalid input
            assertNotNull(e.getMessage());
            assertTrue(e.getMessage().length() > 0);
        }
    }

    @Test
    @DisplayName("Test minifyBlock functionality")
    void testMinifyBlock() {
        String declarations = "color: #ff0000; font-weight: bold; margin: 10px;";
        MinifyResult result = minifier.minifyBlock(declarations);
        
        assertNotNull(result);
        // CSSO converts font-weight: bold to font-weight: 700
        assertEquals("color:red;font-weight:700;margin:10px", result.css());
        assertNull(result.sourceMap());
    }

    @Test
    @DisplayName("Test null input handling")
    void testNullInputHandling() {
        assertThrows(IllegalArgumentException.class, () -> {
            minifier.minify(null);
        });
        
        assertThrows(IllegalArgumentException.class, () -> {
            minifier.minifyBlock(null);
        });
    }

    @Test
    @DisplayName("Test empty CSS input")
    void testEmptyCssInput() {
        MinifyResult result = minifier.minify("");
        assertNotNull(result);
        assertEquals("", result.css());
    }

    @Test
    @DisplayName("Test MinifyOptions factory methods")
    void testMinifyOptionsFactoryMethods() {
        MinifyOptions defaults = MinifyOptions.defaults();
        assertTrue(defaults.restructure());
        assertFalse(defaults.sourceMap());
        assertEquals("<unknown>", defaults.filename());
        
        MinifyOptions minimal = MinifyOptions.minimal();
        assertFalse(minimal.restructure());
        assertEquals(MinifyOptions.CommentHandling.FALSE, minimal.comments());
        
        MinifyOptions withMap = MinifyOptions.withSourceMap("custom.css");
        assertTrue(withMap.sourceMap());
        assertEquals("custom.css", withMap.filename());
    }

    @Test
    @DisplayName("Test repeated minification consistency")
    void testRepeatedMinificationConsistency() {
        String input = """
            .header { background-color: #ffffff; padding: 20px; }
            .content { margin: 10px 15px 20px 25px; }
            .footer { color: #000000; }
            """;
        
        MinifyResult first = minifier.minify(input);
        
        // Run same minification 100 times
        for (int i = 0; i < 100; i++) {
            MinifyResult result = minifier.minify(input);
            assertEquals(first.css(), result.css(), 
                "Minification result should be consistent across multiple calls");
        }
    }

    @Test
    @DisplayName("Test complex CSS with various features")
    void testComplexCss() {
        String input = """
            @media screen and (max-width: 768px) {
                .responsive { display: none; }
            }
            
            .class1, .class2 { color: #ff0000; }
            .class1 { font-size: 16px; }
            .class2 { font-weight: bold; }
            
            @keyframes fadeIn {
                from { opacity: 0; }
                to { opacity: 1; }
            }
            
            .animation { animation: fadeIn 1s ease-in-out; }
            """;
        
        MinifyResult result = minifier.minify(input);
        
        assertNotNull(result);
        String minified = result.css();
        
        // Should contain all essential parts
        assertTrue(minified.contains("@media"), "Should preserve @media rules");
        assertTrue(minified.contains("@keyframes"), "Should preserve @keyframes");
        assertTrue(minified.contains("fadeIn"), "Should preserve animation name");
        assertTrue(minified.contains("color:red"), "Should optimize color");
    }

    private int countOccurrences(String text, String pattern) {
        int count = 0;
        int index = 0;
        while ((index = text.indexOf(pattern, index)) != -1) {
            count++;
            index += pattern.length();
        }
        return count;
    }
}
