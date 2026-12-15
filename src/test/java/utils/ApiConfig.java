package utils;

import io.github.cdimascio.dotenv.Dotenv;

public class ApiConfig {
    public static final Dotenv DOTENV = Dotenv.configure().ignoreIfMissing().load();

    static String get(String name) {
        return DOTENV.get(name);
    }

    public static final String BASE_URI = loadBaseUri();

    static String loadBaseUri() {
        String baseuri = get("BOOKER_BASE_URI");
        if (baseuri == null || baseuri.isBlank()) {
            throw new IllegalStateException("Set BOOKER_BASE_URI in the environment or .env");
        }
        return baseuri;
    }
}
