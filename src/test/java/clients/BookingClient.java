package clients;

import static io.restassured.RestAssured.given;

import java.util.Map;

import io.restassured.response.Response;
import utils.ApiConfig;

public class BookingClient {
    public Response create(String booking) {
        return given()
                .baseUri(ApiConfig.BASE_URI)
                .contentType("application/json")
                .body(booking)
                .when()
                .post("/booking");
    }

    public Response list() {
        return given()
                .baseUri(ApiConfig.BASE_URI)
                .when()
                .get("/booking");
    }

    public Response listByName(String firstName, String lastName) {
        return given()
                .baseUri(ApiConfig.BASE_URI)
                .queryParam("firstname", firstName)
                .queryParam("lastname", lastName)
                .when()
                .get("/booking");
    }

    public Response listByFilters(Map<String, String> filters) {
        return given()
                .baseUri(ApiConfig.BASE_URI)
                .queryParams(filters)
                .when()
                .get("/booking");
    }

    public Response get(int bookingId) {
        return get(Integer.toString(bookingId));
    }

    public Response get(String bookingId) {
        return given()
                .baseUri(ApiConfig.BASE_URI)
                .when()
                .get("/booking/{id}", bookingId);
    }

    public Response put(int bookingId, String token, String booking) {
        return given()
                .baseUri(ApiConfig.BASE_URI)
                .contentType("application/json")
                .cookie("token", token)
                .body(booking)
                .when()
                .put("/booking/{id}", bookingId);
    }

    public Response patch(int bookingId, String token, Map<String, ?> changes) {
        return given()
                .baseUri(ApiConfig.BASE_URI)
                .contentType("application/json")
                .cookie("token", token)
                .body(changes)
                .when()
                .patch("/booking/{id}", bookingId);
    }

    public Response patchWithoutAuthentication(int bookingId, Map<String, ?> changes) {
        return given()
                .baseUri(ApiConfig.BASE_URI)
                .contentType("application/json")
                .body(changes)
                .when()
                .patch("/booking/{id}", bookingId);
    }

    public Response patchWithBasicAuthentication(
            int bookingId, String username, String password, Map<String, ?> changes) {
        return given()
                .baseUri(ApiConfig.BASE_URI)
                .auth().preemptive().basic(username, password)
                .contentType("application/json")
                .body(changes)
                .when()
                .patch("/booking/{id}", bookingId);
    }

    public Response delete(int bookingId, String token) {
        return given()
                .baseUri(ApiConfig.BASE_URI)
                .cookie("token", token)
                .when()
                .delete("/booking/{id}", bookingId);
    }

    public Response deleteWithoutAuthentication(int bookingId) {
        return given()
                .baseUri(ApiConfig.BASE_URI)
                .when()
                .delete("/booking/{id}", bookingId);
    }
}
