package clients;

import static io.restassured.RestAssured.given;

import java.util.Map;

import io.restassured.response.Response;
import utils.ApiConfig;

public class AuthClient {
    public Response createToken(String username, String password) {
        return given()
                .baseUri(ApiConfig.BASE_URI)
                .contentType("application/json")
                .body(Map.of("username", username, "password", password))
                .when()
                .post("/auth");
    }
}
