package be.ugent.knows.idlabFunctions;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertTrue;

final class TestResources {

    private TestResources() {
    }

    static String resource(String path) throws IOException {
        try (InputStream in = Objects.requireNonNull(TestResources.class.getResourceAsStream(path), path + " is on the classpath")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    static void assertMethodsExist(String path, Class<?>... classes) throws IOException {
        Matcher method = Pattern.compile("fnom:method-name \"(\\w+)\"").matcher(resource(path));
        while (method.find()) {
            String name = method.group(1);
            assertTrue(Arrays.stream(classes).flatMap(c -> Arrays.stream(c.getMethods())).anyMatch(m -> m.getName().equals(name)),
                    path + ": " + name + " exists");
        }
    }
}
