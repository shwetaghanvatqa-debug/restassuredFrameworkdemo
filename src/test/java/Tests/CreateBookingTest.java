package Tests;
import Base.BaseTest;
import Payload.PayloadTest;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;
import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.core.IsEqual.equalTo;

public class CreateBookingTest extends BaseTest
{
    static String token;
    static int bookingId;

    // 1. Generate Authentication Token
    @Test(priority =1)
    public void generateToken() {

        String authPayload = """
        {
            "username": "admin",
            "password": "password123"
        }
        """;
        Response response =
                given()
                        .contentType("application/json")
                        .body(authPayload)
                        .when()
                        .post("/auth")
                        .then()
                        .statusCode(200)
                        .body("token", notNullValue())
                        .extract().response();

        token = response.jsonPath().getString("token");

        Assert.assertNotNull(token);

        System.out.println("Token generated: " + token);
    }

    // 2. POST - Create Booking
    @Test(priority = 2, dependsOnMethods ="generateToken")
    public void createBooking()
    {
        Response response =
                given()
                        .contentType("application/json")
                        .body(PayloadTest.createBooking())
                         .when()
                        .post("/booking")
                        .then()
                        .statusCode(200)
                        .body("booking id",greaterThan(0))
                        .body("booking.firstname",equalTo("Shweta"))
                        .extract().response();

        bookingId = response.jsonPath().getInt("booking id");

        System.out.println("Created Booking ID: " + bookingId);
    }

    // 3. GET - Retrieve Booking
    @Test(priority = 3, dependsOnMethods = "createBooking")
    public void getBooking() {

        given()
                .pathParam("id",bookingId)
                .when()
                .get("/booking/{id}")
                .then()
                .statusCode(200)
                .body("firstname",equalTo("Shweta"))
                .body("lastname", equalTo("Automation"));

        System.out.println("Booking retrieved successfully");
    }

    // 4. PUT - Full Update
    @Test(priority = 4, dependsOnMethods = "getBooking")
    public void updateBooking() {

        given()
                .contentType("application/json")
                .header("Cookie", "token=" + token)
                .pathParam("id", bookingId)
                .body(PayloadTest.updateBooking())
                .when()
                .put("/booking/{id}")
                .then()
                .statusCode(200)
                .body("firstname", equalTo("ShwetaUpdated"))
                .body("totalprice", equalTo(2000));

        System.out.println("Booking updated successfully");
    }

    // 5. PATCH - Partial Update
    @Test(priority = 5, dependsOnMethods = "updateBooking")
    public void partialUpdateBooking() {

        given()
                .contentType("application/json")
                .header("Cookie", "token=" + token)
                .pathParam("id", bookingId)
                .body(PayloadTest.partialUpdate())
                .when()
                .patch("/booking/{id}")
                .then()
                .statusCode(200)
                .body("firstname", equalTo("APIUpdated"));

        System.out.println("Partial update successful");
    }

    // 6. DELETE - Delete Booking
    @Test(priority = 6, dependsOnMethods = "partialUpdateBooking")
    public void deleteBooking() {

        given()
                .header("Cookie", "token=" + token)
                .pathParam("id", bookingId)
                .when()
                .delete("/booking/{id}")
                .then()
                .statusCode(201);

        System.out.println("Booking deleted successfully");
    }

    // 7. NEGATIVE - GET Invalid Booking ID
    @Test(priority = 7)
    public void getInvalidBooking() {

        given()
                .pathParam("id", 999999999)
                .when()
                .get("/booking/{id}")
                .then()
                .statusCode(404);

        System.out.println("Negative scenario passed");
    }

    // 8. NEGATIVE - Update Without Valid Authentication
    @Test(priority = 8, dependsOnMethods = "createBooking")
    public void updateWithoutAuthentication() {

        given()
                .contentType("application/json")
                .header("Cookie", "token=invalid-token")
                .pathParam("id", bookingId)
                .body(PayloadTest.updateBooking())
                .when()
                .put("/booking/{id}")
                .then()
                .statusCode(403);

        System.out.println("Invalid authentication test passed");
    }

    // 9. NEGATIVE - Delete Without Valid Authentication
    @Test(priority = 9, dependsOnMethods = "createBooking")
    public void deleteWithoutAuthentication() {

        given()
                .header("Cookie", "token=invalid-token")
                .pathParam("id", bookingId)
                .when()
                .delete("/booking/{id}")
                .then()
                .statusCode(403);

        System.out.println("Unauthorized delete test passed");
    }
}

