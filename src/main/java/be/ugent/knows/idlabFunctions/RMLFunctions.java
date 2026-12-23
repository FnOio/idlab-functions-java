package be.ugent.knows.idlabFunctions;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.apache.commons.text.StringEscapeUtils;

/**
 * The functions of RML-FNML ({@code http://w3id.org/rml/fn/}), described in {@code fno/rml-fn.ttl}.
 * A return value of {@code null} is no value.
 */
public class RMLFunctions {

    /**
     * {@code rml-fn:isNull}: true if the input is null or empty; otherwise false.
     */
    public static Boolean isNull(Object param) {
        return param == null || param.toString().isEmpty();
    }

    /**
     * {@code rml-fn:isNotNull}: true if the input is not null and not empty; otherwise false.
     */
    public static Boolean isNotNull(Object param) {
        return !isNull(param);
    }

    /**
     * {@code rml-fn:equals}: true if the two inputs are equal according to SPARQL operator semantics; otherwise false.
     * Two numbers are equal when their values are, such as 1 and 1.0;
     * a number never equals a string, and no value equals nothing.
     */
    public static Boolean equals(Object param, Object compared) {
        if (param == null || compared == null) {
            return false;
        }
        if (param instanceof Number a && compared instanceof Number b) {
            try {
                return new BigDecimal(a.toString()).compareTo(new BigDecimal(b.toString())) == 0;
            } catch (NumberFormatException e) {
                // NaN or infinity
                return a.doubleValue() == b.doubleValue();
            }
        }
        return param.equals(compared);
    }

    /**
     * {@code rml-fn:notEquals}: true if the two inputs are not equal; otherwise false.
     */
    public static Boolean notEquals(Object param, Object compared) {
        return !equals(param, compared);
    }

    /**
     * {@code rml-fn:IF}: thenValue if boolParam evaluates to true; otherwise elseValue.
     */
    public static Object ifThenElse(Boolean boolParam, Object thenValue, Object elseValue) {
        return Boolean.TRUE.equals(boolParam) ? thenValue : elseValue;
    }

    /**
     * {@code rml-fn:IF} without elseValue, which function-agent calls with two arguments:
     * thenValue if boolParam evaluates to true; otherwise no value.
     */
    public static Object ifThenElse(Boolean boolParam, Object thenValue) {
        return ifThenElse(boolParam, thenValue, null);
    }

    /**
     * {@code rml-fn:helloWorld}: the string "Hello World!".
     */
    public static String helloWorld() {
        return "Hello World!";
    }

    /**
     * {@code rml-fn:toUpperCase}: the input in upper case.
     */
    public static String toUpperCase(String input) {
        return input.toUpperCase();
    }

    /**
     * {@code rml-fn:toUpperCaseURL}: the input in upper case,
     * preceded by "HTTP://" when it does not start with it.
     */
    public static String toUpperCaseURL(String input) {
        String upper = input.toUpperCase();
        return upper.startsWith("HTTP://") ? upper : "HTTP://" + upper;
    }

    /**
     * {@code rml-fn:length}: the number of characters of the input.
     */
    public static Long length(String input) {
        return (long) input.length();
    }

    /**
     * {@code rml-fn:substring}: the input from the character at index {@code from} (starting from 0) to the end.
     * {@code from} equal to the length of the input gives the empty string; a larger {@code from} gives no value.
     */
    public static String substring(String input, Long from) {
        return from < 0 || from > input.length() ? null : input.substring(from.intValue());
    }

    /**
     * {@code rml-fn:replace}: the input with every occurrence of {@code find} replaced by {@code replacement}.
     */
    public static String replace(String input, String find, String replacement) {
        return input.replace(find, replacement);
    }

    /**
     * {@code rml-fn:escape}: the input escaped for the mode "html", "xml", "csv", "url" or "javascript",
     * as GREL's escape; any other mode gives the input.
     */
    public static String escape(String input, String mode) {
        return switch (mode.toLowerCase()) {
            case "html" -> StringEscapeUtils.escapeHtml4(input);
            case "xml" -> StringEscapeUtils.escapeXml11(input);
            case "csv" -> StringEscapeUtils.escapeCsv(input);
            // JavaScript's encodeURIComponent, which keeps ! ' ( ) ~ and encodes a space as %20
            case "url" -> URLEncoder.encode(input, StandardCharsets.UTF_8).replace("+", "%20")
                    .replace("%21", "!").replace("%27", "'").replace("%28", "(").replace("%29", ")").replace("%7E", "~");
            case "javascript" -> StringEscapeUtils.escapeEcmaScript(input);
            default -> input;
        };
    }

    /**
     * {@code rml-fn:parseURL} has three outputs, and function-agent runs only the first,
     * so it is described but not implemented;
     * this method exists because function-agent loads only functions that have a mapping.
     */
    public static String parseURL(String input) {
        throw new UnsupportedOperationException("rml-fn:parseURL has three outputs, and function-agent runs only the first.");
    }
}
