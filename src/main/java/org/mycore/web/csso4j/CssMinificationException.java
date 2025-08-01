package org.mycore.web.csso4j;

/**
 * Exception thrown when CSS minification fails.
 * This typically occurs due to invalid CSS syntax or JavaScript engine errors.
 */
public class CssMinificationException extends RuntimeException {
    
    public CssMinificationException(String message) {
        super(message);
    }
    
    public CssMinificationException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public CssMinificationException(Throwable cause) {
        super("CSS minification failed", cause);
    }
}
