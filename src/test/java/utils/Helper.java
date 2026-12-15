package utils;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;

import clients.AuthClient;

public class Helper {
    public static void validateCredentials(String username, String password) {
        assertNotNull(username, "Set BOOKER_USERNAME before running the test");
        assertNotNull(password, "Set BOOKER_PASSWORD before running the test");
        assertFalse(username.isBlank(), "BOOKER_USERNAME must not be blank");
        assertFalse(password.isBlank(), "BOOKER_PASSWORD must not be blank");
    }

    public static String generateToken(String username, String password) {
        validateCredentials(username, password);

        String token = new AuthClient().createToken(username, password)
                .then()
                .statusCode(200)
                .extract()
                .path("token");

        assertNotNull(token, "Authentication did not return a token");
        assertFalse(token.isBlank(), "Authentication returned a blank token");
        return token;
    }
}