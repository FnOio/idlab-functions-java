package be.ugent.knows.idlabFunctions;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class RMLFunctionsTest {

    @Test
    public void isNull() {
        assertTrue(RMLFunctions.isNull(null));
        assertTrue(RMLFunctions.isNull(""));
        assertFalse(RMLFunctions.isNull(0L));
        assertFalse(RMLFunctions.isNotNull(""));
        assertTrue(RMLFunctions.isNotNull("a"));
    }

    @Test
    public void equals() {
        assertTrue(RMLFunctions.equals("a", "a"));
        assertTrue(RMLFunctions.equals(1L, new BigDecimal("1.0")));
        assertTrue(RMLFunctions.equals(true, true));
        assertFalse(RMLFunctions.equals("1", 1L));
        assertFalse(RMLFunctions.equals(Double.NaN, Double.NaN));
        assertFalse(RMLFunctions.equals(null, null));
        assertFalse(RMLFunctions.equals("a", null));
        assertTrue(RMLFunctions.notEquals("a", "b"));
        assertTrue(RMLFunctions.notEquals(null, "a"));
        assertFalse(RMLFunctions.notEquals(2, 2L));
    }

    @Test
    public void ifThenElse() {
        assertEquals("then", RMLFunctions.ifThenElse(true, "then", "else"));
        assertEquals(2L, RMLFunctions.ifThenElse(false, 1L, 2L));
        assertNull(RMLFunctions.ifThenElse(false, "then", null));
        assertNull(RMLFunctions.ifThenElse(null, "then", null));
        assertNull(RMLFunctions.ifThenElse(false, "then"));
    }

    @Test
    public void helloWorld() {
        assertEquals("Hello World!", RMLFunctions.helloWorld());
    }

    @Test
    public void toUpperCase() {
        assertEquals("VENUS", RMLFunctions.toUpperCase("venus"));
    }

    @Test
    public void toUpperCaseURL() {
        assertEquals("HTTP://EXAMPLE.COM/VENUS", RMLFunctions.toUpperCaseURL("http://example.com/venus"));
        assertEquals("HTTP://VENUS", RMLFunctions.toUpperCaseURL("venus"));
    }

    @Test
    public void length() {
        assertEquals(Long.valueOf(5), RMLFunctions.length("venus"));
    }

    @Test
    public void substring() {
        assertEquals("nus", RMLFunctions.substring("venus", 2L));
        assertEquals("", RMLFunctions.substring("venus", 5L));
        assertNull(RMLFunctions.substring("venus", 6L));
        assertNull(RMLFunctions.substring("venus", -1L));
    }

    @Test
    public void replace() {
        assertEquals("b.b.", RMLFunctions.replace("a.a.", "a.", "b."));
    }

    @Test
    public void escape() {
        assertEquals("Tom &amp; Jerry", RMLFunctions.escape("Tom & Jerry", "html"));
        assertEquals("&lt;a&gt; &apos;b&apos;", RMLFunctions.escape("<a> 'b'", "xml"));
        assertEquals("\"a,\"\"b\"\"\"", RMLFunctions.escape("a,\"b\"", "csv"));
        assertEquals("a%20b%2Fc!'()~%C3%A9", RMLFunctions.escape("a b/c!'()~é", "url"));
        assertEquals("it\\'s \\\"x\\\"", RMLFunctions.escape("it's \"x\"", "javascript"));
        assertEquals("a b", RMLFunctions.escape("a b", "unknown"));
    }

    @Test
    public void everyMappedMethodExists() throws IOException {
        TestResources.assertMethodsExist("/fno/rml-fn_java_mapping.ttl", RMLFunctions.class);
    }

    @Test
    public void everyFunctionIsMappedAndEveryParameterHasAPredicateAndType() throws IOException {
        String description = TestResources.resource("/fno/rml-fn.ttl");
        String mapping = TestResources.resource("/fno/rml-fn_java_mapping.ttl");
        Matcher function = Pattern.compile("(?m)^(rml-fn:\\w+)\\R(?:#.*\\R)?\\s+a\\s+fno:Function\\b").matcher(description);
        int functions = 0;
        while (function.find()) {
            functions++;
            assertTrue(Pattern.compile("fno:function\\s+" + function.group(1) + "\\s*;").matcher(mapping).find(),
                    function.group(1) + " has a mapping");
        }
        assertEquals(13, functions);
        Matcher parameter = Pattern.compile("(?m)^(rml-fn:\\w+)\\R\\s+a\\s+fno:(?:Parameter|Output)\\b").matcher(description);
        int parameters = 0;
        while (parameter.find()) {
            parameters++;
            String p = parameter.group(1);
            String statements = statements(description, p) + statements(mapping, p);
            assertTrue(statements.contains("fno:predicate " + p + " "), p + " has itself as fno:predicate");
            assertTrue(statements.contains("fno:type "), p + " has an fno:type");
        }
        assertEquals(17, parameters);
    }

    /** The statements of the Turtle that have the given subject. */
    private static String statements(String ttl, String subject) {
        Matcher m = Pattern.compile("(?ms)^" + Pattern.quote(subject) + "\\s.*?\\s\\.\\s*$").matcher(ttl);
        StringBuilder all = new StringBuilder();
        while (m.find()) {
            all.append(m.group()).append('\n');
        }
        return all.toString();
    }
}
