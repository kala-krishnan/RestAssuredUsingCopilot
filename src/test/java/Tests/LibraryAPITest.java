package Tests;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LibraryAPITest {

    @Test
    public void getBooks_returns200() {
        given()
                .spec(RequestSpecFactory.getRequestSpec())
        .when()
                .get(Endpoints.BOOKS.path())
        .then()
                .statusCode(200);
    }

    @Test
    public void getBooks_responseContainsListOfBooks() {
        Response resp = given()
                .spec(RequestSpecFactory.getRequestSpec())
        .when()
                .get(Endpoints.BOOKS.path())
        .then()
                .statusCode(200)
                .extract()
                .response();

        JsonPath jp = resp.jsonPath();

        // Try treating the root as a JSON array
        List<?> rootList = null;
        try {
            rootList = jp.getList("$");
        } catch (Exception ignored) {
        }

        boolean hasBooks = rootList != null && !rootList.isEmpty();

        // If root wasn't an array, check for an object with a 'books' array
        if (!hasBooks) {
            List<?> books = null;
            try {
                books = jp.getList("books");
            } catch (Exception ignored) {
            }
            hasBooks = books != null && !books.isEmpty();
        }

        assertTrue(hasBooks, "Response body does not appear to contain a list of books");
    }

    // New test: POST a new book and validate creation
    @Test
    public void addBook_createsBook() {
        // Use the exact JSON provided by the user
        String jsonBody = "{\"title\": \"Environment 2\", \"author\": \"Kala\", \"genre\": \"fiction\", \"yearPublished\": 1960}";

        Response resp = given()
                .spec(RequestSpecFactory.getRequestSpec())
                .body(jsonBody)
        .when()
                .post(Endpoints.BOOKS.path())
        .then()
                .extract()
                .response();

        int status = resp.getStatusCode();
        assertTrue(status >= 200 && status < 300, "Expected 2xx status but was " + status);

        String body = resp.getBody() == null ? "" : resp.getBody().asString();
        assertTrue(body.contains("Environment 2"), "Response body does not contain the posted title. Body: " + body);
        assertTrue(body.contains("Kala"), "Response body does not contain the posted author. Body: " + body);
    }

}
