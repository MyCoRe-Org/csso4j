package org.mycore.web.csso4j;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for MinifyOptions and MinifyResult records.
 */
class RecordsTest {

    @Test
    @DisplayName("MinifyOptions equality and immutability")
    void testMinifyOptionsEquality() {
        MinifyOptions options1 = new MinifyOptions(
            true, false, "test.css", false, false, MinifyOptions.CommentHandling.EXCLAMATION, false, null
        );

        MinifyOptions options2 = new MinifyOptions(
            true, false, "test.css", false, false, MinifyOptions.CommentHandling.EXCLAMATION, false, null
        );

        MinifyOptions options3 = new MinifyOptions(
            false, false, "test.css", false, false, MinifyOptions.CommentHandling.EXCLAMATION, false, null
        );

        assertEquals(options1, options2, "Equal options should be equal");
        assertNotEquals(options1, options3, "Different options should not be equal");
        assertEquals(options1.hashCode(), options2.hashCode(), "Equal options should have same hash code");
    }

    @Test
    @DisplayName("MinifyOptions toString")
    void testMinifyOptionsToString() {
        MinifyOptions options = MinifyOptions.defaults();
        String toString = options.toString();

        assertNotNull(toString);
        assertTrue(toString.contains("MinifyOptions"));
        assertTrue(toString.contains("restructure=true"));
        assertTrue(toString.contains("sourceMap=false"));
    }

    @Test
    @DisplayName("MinifyResult equality and immutability")
    void testMinifyResultEquality() {
        MinifyResult result1 = new MinifyResult("body{color:red}", null);
        MinifyResult result2 = new MinifyResult("body{color:red}", null);
        MinifyResult result3 = new MinifyResult("body{color:blue}", null);

        assertEquals(result1, result2, "Equal results should be equal");
        assertNotEquals(result1, result3, "Different results should not be equal");
        assertEquals(result1.hashCode(), result2.hashCode(), "Equal results should have same hash code");
    }

    @Test
    @DisplayName("MinifyResult factory methods")
    void testMinifyResultFactoryMethods() {
        MinifyResult result1 = MinifyResult.of("body{color:red}");
        assertEquals("body{color:red}", result1.css());
        assertNull(result1.sourceMap());
        assertFalse(result1.hasSourceMap());

        MinifyResult result2 = MinifyResult.of("body{color:blue}", "{\"mappings\":\"\"}");
        assertEquals("body{color:blue}", result2.css());
        assertEquals("{\"mappings\":\"\"}", result2.sourceMap());
        assertTrue(result2.hasSourceMap());
    }

    @Test
    @DisplayName("MinifyResult hasSourceMap edge cases")
    void testMinifyResultHasSourceMapEdgeCases() {
        MinifyResult result1 = new MinifyResult("css", null);
        assertFalse(result1.hasSourceMap());

        MinifyResult result2 = new MinifyResult("css", "");
        assertFalse(result2.hasSourceMap());

        MinifyResult result3 = new MinifyResult("css", "   ");
        assertFalse(result3.hasSourceMap());

        MinifyResult result4 = new MinifyResult("css", "{}");
        assertTrue(result4.hasSourceMap());
    }

    @Test
    @DisplayName("Test all MinifyOptions constructors and accessors")
    void testMinifyOptionsAccessors() {
        MinifyOptions options = new MinifyOptions(
            true,                // restructure
            true,                // sourceMap
            "styles.css",        // filename
            true,                // debug
            true,                // forceMediaMerge
            MinifyOptions.CommentHandling.FIRST_EXCLAMATION, // comments
            true,                // cloneAst
            "usageData"          // usageData
        );

        assertTrue(options.restructure());
        assertTrue(options.sourceMap());
        assertEquals("styles.css", options.filename());
        assertTrue(options.debug());
        assertTrue(options.forceMediaMerge());
        assertEquals(MinifyOptions.CommentHandling.FIRST_EXCLAMATION, options.comments());
        assertTrue(options.cloneAst());
        assertEquals("usageData", options.usageData());
    }

    @Test
    @DisplayName("MinifyOptions defaults factory method")
    void testMinifyOptionsDefaults() {
        MinifyOptions defaults = MinifyOptions.defaults();

        assertTrue(defaults.restructure());
        assertFalse(defaults.sourceMap());
        assertEquals("<unknown>", defaults.filename());
        assertFalse(defaults.debug());
        assertFalse(defaults.forceMediaMerge());
        assertEquals(MinifyOptions.CommentHandling.EXCLAMATION, defaults.comments());
        assertFalse(defaults.cloneAst());
        assertNull(defaults.usageData());
    }

    @Test
    @DisplayName("MinifyOptions minimal factory method")
    void testMinifyOptionsMinimal() {
        MinifyOptions minimal = MinifyOptions.minimal();

        assertFalse(minimal.restructure());
        assertFalse(minimal.sourceMap());
        assertEquals("<unknown>", minimal.filename());
        assertFalse(minimal.debug());
        assertFalse(minimal.forceMediaMerge());
        assertEquals(MinifyOptions.CommentHandling.FALSE, minimal.comments());
        assertFalse(minimal.cloneAst());
        assertNull(minimal.usageData());
    }

    @Test
    @DisplayName("MinifyOptions withSourceMap factory method")
    void testMinifyOptionsWithSourceMap() {
        MinifyOptions withMap = MinifyOptions.withSourceMap("custom.css");

        assertTrue(withMap.restructure());
        assertTrue(withMap.sourceMap());
        assertEquals("custom.css", withMap.filename());
        assertFalse(withMap.debug());
        assertFalse(withMap.forceMediaMerge());
        assertEquals(MinifyOptions.CommentHandling.EXCLAMATION, withMap.comments());
        assertFalse(withMap.cloneAst());
        assertNull(withMap.usageData());
    }
}
