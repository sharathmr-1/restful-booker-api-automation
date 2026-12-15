package com.portfolio;

import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.not;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.testng.annotations.Test;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import clients.AuthClient;
import clients.BookingClient;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import utils.ApiConfig;
import utils.Helper;
import utils.ResourceUtils;

@Epic ("Restful Booker")
@Feature ("Booking management")
public class BookingTest {

    private static final String USERNAME = ApiConfig.DOTENV.get("BOOKER_USERNAME");
    private static final String PASSWORD = ApiConfig.DOTENV.get("BOOKER_PASSWORD");
    private static final AuthClient AUTH_CLIENT = new AuthClient();
    private static final BookingClient BOOKING_CLIENT = new BookingClient();

    @Test
    @Description("Verify that creating a booking returns HTTP 200, a positive booking ID, and the submitted first name and total price.")
    public void shouldCreateBooking() throws IOException {

        String token = Helper.generateToken(USERNAME, PASSWORD);
        String booking = ResourceUtils.readResource("/booking.json");

        Response response = BOOKING_CLIENT.create(booking)
                .then()
                .statusCode(200)
                .extract()
                .response();
        int bookingId = response.path("bookingid");

        try (BookingCleanup cleanup = new BookingCleanup(token, bookingId)) {
            response.then()
                    .body("bookingid", greaterThan(0))
                    .body("booking.firstname", equalTo("Sharath"))
                    .body("booking.totalprice", equalTo(150));
        }
    }

    @Test
    @Description("Verify that a newly created booking can be retrieved by ID with the expected guest name, total price, and deposit status.")
    public void shouldGetBookingDetails() throws IOException {

        String token = Helper.generateToken(USERNAME, PASSWORD);
        String booking = ResourceUtils.readResource("/booking.json");

        Response response = BOOKING_CLIENT.create(booking)
                .then()
                .statusCode(200)
                .extract()
                .response();
        int bookingId = response.path("bookingid");

        try (BookingCleanup cleanup = new BookingCleanup(token, bookingId)) {
            response.then().body("booking.depositpaid", equalTo(true));
            BOOKING_CLIENT.get(bookingId)
                    .then()
                    .statusCode(200)
                    .body("firstname", equalTo("Sharath"))
                    .body("totalprice", equalTo(150))
                    .body("depositpaid", equalTo(true));
        }
    }

    @Test
    @Description("Verify that valid credentials return HTTP 200 and a non-empty authentication token.")
    public void authTest() {
        Helper.validateCredentials(USERNAME, PASSWORD);
        AUTH_CLIENT.createToken(USERNAME, PASSWORD)
                .then()
                .statusCode(200)
                .body("token", not(emptyOrNullString()));
    }

    @Test
    @Description("Verify that an authenticated PATCH persists the updated total price without changing the other booking fields.")
    public void shouldUpdateBooking() throws IOException {

        String token = Helper.generateToken(USERNAME, PASSWORD);

        String booking = ResourceUtils.readResource("/booking.json");

        int bookingId = BOOKING_CLIENT.create(booking)
                .then()
                .statusCode(200)
                .extract()
                .path("bookingid");

        try (BookingCleanup cleanup = new BookingCleanup(token, bookingId)) {
            BOOKING_CLIENT.patch(bookingId, token, Map.of("totalprice", 250))
                    .then()
                    .statusCode(200)
                    .body("firstname", equalTo("Sharath"))
                    .body("totalprice", equalTo(250))
                    .body("depositpaid", equalTo(true));

            BOOKING_CLIENT.get(bookingId)
                    .then()
                    .statusCode(200)
                    .body("firstname", equalTo("Sharath"))
                    .body("lastname", equalTo("Gowda"))
                    .body("totalprice", equalTo(250))
                    .body("depositpaid", equalTo(true))
                    .body("bookingdates.checkin", equalTo("2024-06-01"))
                    .body("bookingdates.checkout", equalTo("2024-06-10"))
                    .body("additionalneeds", equalTo("Breakfast"));
        }
    }

    @Test
    @Description("Verify that the booking list contains numeric IDs and includes a booking created by this test.")
    public void shouldGetBookingIDs() throws IOException {
        String token = Helper.generateToken(USERNAME, PASSWORD);
        String booking = ResourceUtils.readResource("/booking.json");

        try (BookingCleanup cleanup = new BookingCleanup(token, createBooking(booking))) {
            BOOKING_CLIENT.list()
                    .then()
                    .statusCode(200)
                    .body("$", instanceOf(List.class))
                    .body("bookingid", everyItem(instanceOf(Number.class)))
                    .body("bookingid", hasItem(cleanup.bookingId));
        }
    }

    @Test
    @Description("Verify that an authenticated PUT returns the expected booking fields and that a subsequent GET confirms the updated name and price.")
    public void shouldFullyUpdateBooking() throws IOException {

        String token = Helper.generateToken(USERNAME, PASSWORD);

        String booking = ResourceUtils.readResource("/booking.json");
        String updateBooking = ResourceUtils.readResource("/booking-update.json");

        int bookingId = BOOKING_CLIENT.create(booking)
                .then()
                .statusCode(200)
                .extract()
                .path("bookingid");

        try (BookingCleanup cleanup = new BookingCleanup(token, bookingId)) {
            BOOKING_CLIENT.put(bookingId, token, updateBooking)
                    .then()
                    .statusCode(200)
                    .body("firstname", equalTo("Heyaan"))
                    .body("lastname", equalTo("Gowda"))
                    .body("bookingdates.checkin", equalTo("2024-06-01"))
                    .body("bookingdates.checkout", equalTo("2024-06-10"))
                    .body("totalprice", equalTo(250))
                    .body("additionalneeds", equalTo("Breakfast"))
                    .body("depositpaid", equalTo(true));

            BOOKING_CLIENT.get(bookingId)
                    .then()
                    .statusCode(200)
                    .body("firstname", equalTo("Heyaan"))
                    .body("totalprice", equalTo(250));
        }
    }

    @Test
    @Description("Verify that authenticated deletion returns HTTP 201 and that retrieving the deleted booking returns HTTP 404.")
    public void shouldDeleteBooking() throws IOException {

        String token = Helper.generateToken(USERNAME, PASSWORD);

        int bookingid = BOOKING_CLIENT.create(ResourceUtils.readResource("/booking.json"))
                .then()
                .statusCode(200)
                .extract()
                .path("bookingid");

        BOOKING_CLIENT.delete(bookingid, token)
                .then()
                .statusCode(201);

        BOOKING_CLIENT.get(bookingid)
                .then()
                .statusCode(404);
    }

    @Test
    @Description("Verify that filtering by both names includes the matching booking and excludes bookings with a different first or last name.")
    public void shouldFilterBookingByFirstAndLastNames() throws IOException {

        String token = Helper.generateToken(USERNAME, PASSWORD);

        String id = java.util.UUID.randomUUID().toString().substring(0, 8);
        String firstName = "Test" + id;
        String lastName = "Filter" + id;
        ObjectNode booking = new ObjectMapper().readValue(
                ResourceUtils.readResource("/booking.json"), ObjectNode.class);
        booking.put("firstname", firstName);
        booking.put("lastname", lastName);

        ObjectNode differentFirstName = booking.deepCopy();
        differentFirstName.put("firstname", firstName + "Other");
        ObjectNode differentLastName = booking.deepCopy();
        differentLastName.put("lastname", lastName + "Other");

        try (BookingCleanup matching = new BookingCleanup(token, createBooking(booking.toString()));
                BookingCleanup wrongFirst = new BookingCleanup(token, createBooking(differentFirstName.toString()));
                BookingCleanup wrongLast = new BookingCleanup(token, createBooking(differentLastName.toString()))) {
            BOOKING_CLIENT.listByName(firstName, lastName)
                    .then()
                    .statusCode(200)
                    .body("bookingid", hasItem(matching.bookingId))
                    .body("bookingid", not(hasItem(wrongFirst.bookingId)))
                    .body("bookingid", not(hasItem(wrongLast.bookingId)));
        }
    }

    @Test
    @Description("Verify that invalid credentials return HTTP 200 with a Bad credentials reason and no authentication token.")
    public void shouldRejectInvalidCredentials() {
        AUTH_CLIENT.createToken("invalid-user", "invalid-password")
                .then()
                .statusCode(200)
                .body("reason", equalTo("Bad credentials"))
                .body("token", org.hamcrest.Matchers.nullValue());
    }

    @Test
    @Description("Verify that PATCH without authentication returns HTTP 403 and leaves the original total price unchanged.")
    public void shouldRejectPatchWithoutAuthentication() throws IOException {
        String cleanupToken = Helper.generateToken(USERNAME, PASSWORD);
        String booking = ResourceUtils.readResource("/booking.json");

        int bookingId = BOOKING_CLIENT.create(booking)
                .then()
                .statusCode(200)
                .extract()
                .path("bookingid");

        try {
            BOOKING_CLIENT.patchWithoutAuthentication(bookingId, Map.of("totalprice", 999))
                    .then()
                    .statusCode(403);

            BOOKING_CLIENT.get(bookingId)
                    .then()
                    .statusCode(200)
                    .body("totalprice", equalTo(150));
        } finally {
            BOOKING_CLIENT.delete(bookingId, cleanupToken)
                    .then()
                    .statusCode(201);
        }
    }

    @Test
    @Description("Verify that DELETE without authentication returns HTTP 403 and leaves the booking accessible.")
    public void shouldRejectDeleteWithoutAuthentication() throws IOException {
        String cleanupToken = Helper.generateToken(USERNAME, PASSWORD);

        int bookingId = BOOKING_CLIENT.create(ResourceUtils.readResource("/booking.json"))
                .then()
                .statusCode(200)
                .extract()
                .path("bookingid");

        try {
            BOOKING_CLIENT.deleteWithoutAuthentication(bookingId)
                    .then()
                    .statusCode(403);

            BOOKING_CLIENT.get(bookingId)
                    .then()
                    .statusCode(200);
        } finally {
            BOOKING_CLIENT.delete(bookingId, cleanupToken)
                    .then()
                    .statusCode(201);
        }
    }

    @Test
    @Description("Verify that retrieving a generated nonexistent booking identifier returns HTTP 404.")
    public void shouldReturnNotFoundForUnknownBookingId() {
        String bookingId = "missing-" + java.util.UUID.randomUUID();

        BOOKING_CLIENT.get(bookingId)
                .then()
                .statusCode(404);
    }

    private static int createBooking(String booking) {
        return BOOKING_CLIENT.create(booking)
                .then()
                .statusCode(200)
                .extract()
                .path("bookingid");
    }

    private static final class BookingCleanup implements AutoCloseable {
        private final String token;
        private final int bookingId;

        private BookingCleanup(String token, int bookingId) {
            this.token = token;
            this.bookingId = bookingId;
        }

        @Override
        public void close() {
            BOOKING_CLIENT.delete(bookingId, token)
                    .then()
                    .statusCode(201);
        }
    }
}