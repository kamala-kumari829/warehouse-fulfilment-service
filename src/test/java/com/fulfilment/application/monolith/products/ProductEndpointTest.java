package com.fulfilment.application.monolith.products;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.core.IsNot.not;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class ProductEndpointTest {

  @Test
  public void testCrudProduct() {
    final String path = "product";

    // List all, should have all 3 products the database has initially:
    given()
        .when()
        .get(path)
        .then()
        .statusCode(200)
        .body(containsString("TONSTAD"), containsString("KALLAX"), containsString("BESTÅ"));

    // Delete the TONSTAD:
    given().when().delete(path + "/1").then().statusCode(204);

    // List all, TONSTAD should be missing now:
    given()
        .when()
        .get(path)
        .then()
        .statusCode(200)
        .body(not(containsString("TONSTAD")), containsString("KALLAX"), containsString("BESTÅ"));
  }

  @Test
  public void testGetAllProducts() {
    given()
        .when()
        .get("product")
        .then()
        .statusCode(200)
        .body("size()", is(notNullValue()));
  }

  @Test
  public void testGetSingleProduct() {
    given()
        .when()
        .get("product/2")
        .then()
        .statusCode(200)
        .body("id", is(2))
        .body("name", containsString("KALLAX"));
  }

  @Test
  public void testGetNonExistentProduct() {
    given()
        .when()
        .get("product/99999")
        .then()
        .statusCode(404);
  }

  @Test
  public void testCreateProduct() {
    String productJson = "{\"name\": \"MALM\", \"description\": \"Bed frame\", \"price\": 249.99, \"stock\": 15}";
    
    given()
        .contentType(ContentType.JSON)
        .body(productJson)
        .when()
        .post("product")
        .then()
        .statusCode(201)
        .body("name", is("MALM"))
        .body("description", is("Bed frame"))
        .body("price", is(249.99f))
        .body("stock", is(15));
  }

  @Test
  public void testCreateProductWithId() {
    String productJson = "{\"id\": 100, \"name\": \"HEMNES\", \"description\": \"Dresser\", \"price\": 299.99, \"stock\": 10}";
    
    given()
        .contentType(ContentType.JSON)
        .body(productJson)
        .when()
        .post("product")
        .then()
        .statusCode(422);
  }

  @Test
  public void testUpdateProduct() {
    // Create a product first
    String createJson = "{\"name\": \"BILLY\", \"description\": \"Bookcase\", \"price\": 79.99, \"stock\": 25}";
    Integer productId = given()
        .contentType(ContentType.JSON)
        .body(createJson)
        .when()
        .post("product")
        .then()
        .statusCode(201)
        .extract()
        .path("id");

    // Update the product
    String updateJson = "{\"name\": \"BILLY Updated\", \"description\": \"Tall Bookcase\", \"price\": 99.99, \"stock\": 30}";
    given()
        .contentType(ContentType.JSON)
        .body(updateJson)
        .when()
        .put("product/" + productId)
        .then()
        .statusCode(200)
        .body("name", is("BILLY Updated"))
        .body("description", is("Tall Bookcase"))
        .body("price", is(99.99f))
        .body("stock", is(30));
  }

  @Test
  public void testUpdateNonExistentProduct() {
    String updateJson = "{\"name\": \"GHOST\", \"description\": \"Invisible\", \"price\": 0.0, \"stock\": 0}";
    
    given()
        .contentType(ContentType.JSON)
        .body(updateJson)
        .when()
        .put("product/99999")
        .then()
        .statusCode(404);
  }

  @Test
  public void testUpdateProductWithoutName() {
    String updateJson = "{\"description\": \"No name\", \"price\": 50.0, \"stock\": 5}";
    
    given()
        .contentType(ContentType.JSON)
        .body(updateJson)
        .when()
        .put("product/2")
        .then()
        .statusCode(422);
  }

  @Test
  public void testDeleteProduct() {
    // Create a product first
    String createJson = "{\"name\": \"PAX\", \"description\": \"Wardrobe\", \"price\": 399.99, \"stock\": 8}";
    Integer productId = given()
        .contentType(ContentType.JSON)
        .body(createJson)
        .when()
        .post("product")
        .then()
        .statusCode(201)
        .extract()
        .path("id");

    // Delete the product
    given()
        .when()
        .delete("product/" + productId)
        .then()
        .statusCode(204);

    // Verify it's deleted
    given()
        .when()
        .get("product/" + productId)
        .then()
        .statusCode(404);
  }

  @Test
  public void testDeleteNonExistentProduct() {
    given()
        .when()
        .delete("product/99999")
        .then()
        .statusCode(404);
  }

  @Test
  public void testCreateProductWithNegativePrice() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"name\": \"Bad Price\", \"price\": -10.0, \"stock\": 5}")
        .when()
        .post("product")
        .then()
        .statusCode(422);
  }

  @Test
  public void testCreateProductWithNegativeStock() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"name\": \"Bad Stock\", \"price\": 10.0, \"stock\": -3}")
        .when()
        .post("product")
        .then()
        .statusCode(422);
  }

  @Test
  public void testUpdateProductWithNegativePrice() {
    Integer productId = given()
        .contentType(ContentType.JSON)
        .body("{\"name\": \"LACK\", \"price\": 20.0, \"stock\": 5}")
        .when().post("product")
        .then().statusCode(201)
        .extract().path("id");

    given()
        .contentType(ContentType.JSON)
        .body("{\"name\": \"LACK\", \"price\": -5.0, \"stock\": 5}")
        .when()
        .put("product/" + productId)
        .then()
        .statusCode(422);
  }

  @Test
  public void testUpdateProductWithNegativeStock() {
    Integer productId = given()
        .contentType(ContentType.JSON)
        .body("{\"name\": \"POÄNG\", \"price\": 99.0, \"stock\": 10}")
        .when().post("product")
        .then().statusCode(201)
        .extract().path("id");

    given()
        .contentType(ContentType.JSON)
        .body("{\"name\": \"POÄNG\", \"price\": 99.0, \"stock\": -1}")
        .when()
        .put("product/" + productId)
        .then()
        .statusCode(422);
  }
}
