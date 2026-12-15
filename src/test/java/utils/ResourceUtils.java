package utils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public final class ResourceUtils {
    private ResourceUtils() {
    }

    public static String readResource(String path) throws IOException {
        try (InputStream stream = ResourceUtils.class.getResourceAsStream(path)) {
            if (stream == null) {
                throw new IllegalStateException("Resource not found: " + path);
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
