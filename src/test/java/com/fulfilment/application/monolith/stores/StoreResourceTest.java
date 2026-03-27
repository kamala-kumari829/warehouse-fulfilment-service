package com.fulfilment.application.monolith.stores;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;

@QuarkusTest
public class StoreResourceTest {

    @Test
    public void testCreateStore() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"name\": \"Test Store\", \"quantityProductsInStock\": 10}")
                .when().post("/store")
                .then()
                .statusCode(201)
                .body("name", is("Test Store"))
                .body("quantityProductsInStock", is(10));
    }

    @Test
    public void testGetStore() {
        // First create a store
        given()
                .contentType(ContentType.JSON)
                .body("{\"name\": \"Test Store 2\", \"quantityProductsInStock\": 5}")
                .when().post("/store")
                .then()
                .statusCode(201);

        // Then get it
        given()
                .when().get("/store")
                .then()
                .statusCode(200);
    }

    @Test
    public void testUpdateStore() {
        // First create a store
        String response = given()
                .contentType(ContentType.JSON)
                .body("{\"name\": \"Test Store 3\", \"quantityProductsInStock\": 5}")
                .when().post("/store")
                .then()
                .statusCode(201)
                .extract().body().asString();

        // Extract ID from response (simplified for test)
        given()
                .contentType(ContentType.JSON)
                .body("{\"name\": \"Updated Store\", \"quantityProductsInStock\": 15}")
                .when().put("/store/1")  // Assuming ID 1 for simplicity
                .then()
                .statusCode(200);
    }

    @Test
    public void testGetAllStores() {
        given()
                .when()
                .get("/store")
                .then()
                .statusCode(200)
                .body("size()", is(notNullValue()));
    }

    @Test
    public void testGetSingleStore() {
        // Create a store first
        Integer storeId = given()
                .contentType(ContentType.JSON)
                .body("{\"name\": \"Single Test Store\", \"quantityProductsInStock\": 20}")
                .when()
                .post("/store")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        // Get the store
        given()
                .when()
                .get("/store/" + storeId)
                .then()
                .statusCode(200)
                .body("id", is(storeId))
                .body("name", is("Single Test Store"))
                .body("quantityProductsInStock", is(20));
    }

    @Test
    public void testGetNonExistentStore() {
        given()
                .when()
                .get("/store/99999")
                .then()
                .statusCode(404);
    }

    @Test
    public void testCreateStoreWithId() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"id\": 100, \"name\": \"Invalid Store\", \"quantityProductsInStock\": 10}")
                .when()
                .post("/store")
                .then()
                .statusCode(422);
    }

    @Test
    public void testUpdateStoreWithoutName() {
        // Create a store first
        Integer storeId = given()
                .contentType(ContentType.JSON)
                .body("{\"name\": \"Update Test Store\", \"quantityProductsInStock\": 15}")
                .when()
                .post("/store")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        // Try to update without name
        given()
                .contentType(ContentType.JSON)
                .body("{\"quantityProductsInStock\": 25}")
                .when()
                .put("/store/" + storeId)
                .then()
                .statusCode(422);
    }

    @Test
    public void testUpdateNonExistentStore() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"name\": \"Ghost Store\", \"quantityProductsInStock\": 5}")
                .when()
                .put("/store/99999")
                .then()
                .statusCode(404);
    }

    @Test
    public void testPatchStore() {
        // Create a store first
        Integer storeId = given()
                .contentType(ContentType.JSON)
                .body("{\"name\": \"Patch Test Store\", \"quantityProductsInStock\": 10}")
                .when()
                .post("/store")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        // Patch only the quantity
        given()
                .contentType(ContentType.JSON)
                .body("{\"quantityProductsInStock\": 30}")
                .when()
                .patch("/store/" + storeId)
                .then()
                .statusCode(200)
                .body("name", is("Patch Test Store"))
                .body("quantityProductsInStock", is(30));
    }

    @Test
    public void testPatchNonExistentStore() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"name\": \"Patched Ghost\"}")
                .when()
                .patch("/store/99999")
                .then()
                .statusCode(404);
    }

    @Test
    public void testDeleteStore() {
        // Create a store first
        Integer storeId = given()
                .contentType(ContentType.JSON)
                .body("{\"name\": \"Delete Test Store\", \"quantityProductsInStock\": 12}")
                .when()
                .post("/store")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        // Delete the store
        given()
                .when()
                .delete("/store/" + storeId)
                .then()
                .statusCode(204);

        // Verify it's deleted
        given()
                .when()
                .get("/store/" + storeId)
                .then()
                .statusCode(404);
    }

    @Test
    public void testDeleteNonExistentStore() {
        given()
                .when()
                .delete("/store/99999")
                .then()
                .statusCode(404);
    }

    @Test
    public void testCreateStoreWithNegativeStock() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"name\": \"Negative Stock Store\", \"quantityProductsInStock\": -5}")
                .when()
                .post("/store")
                .then()
                .statusCode(422);
    }

    @Test
    public void testUpdateStoreWithNegativeStock() {
        Integer storeId = given()
                .contentType(ContentType.JSON)
                .body("{\"name\": \"Valid Store\", \"quantityProductsInStock\": 10}")
                .when().post("/store")
                .then().statusCode(201)
                .extract().path("id");

        given()
                .contentType(ContentType.JSON)
                .body("{\"name\": \"Valid Store\", \"quantityProductsInStock\": -1}")
                .when()
                .put("/store/" + storeId)
                .then()
                .statusCode(422);
    }

    @Test
    public void testPatchStoreWithNegativeStock() {
        Integer storeId = given()
                .contentType(ContentType.JSON)
                .body("{\"name\": \"Patch Negative Store\", \"quantityProductsInStock\": 10}")
                .when().post("/store")
                .then().statusCode(201)
                .extract().path("id");

        given()
                .contentType(ContentType.JSON)
                .body("{\"quantityProductsInStock\": -3}")
                .when()
                .patch("/store/" + storeId)
                .then()
                .statusCode(422);
    }
}