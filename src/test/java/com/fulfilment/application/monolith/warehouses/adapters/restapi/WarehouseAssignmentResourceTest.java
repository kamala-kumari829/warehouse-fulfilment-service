package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;

@QuarkusTest
public class WarehouseAssignmentResourceTest {

    @Test
    public void testAssignProductToWarehouse() {
        // Create a warehouse with valid location that allows multiple warehouses
        given()
                .contentType(ContentType.JSON)
                .body("{\"businessUnitCode\": \"TEST.WAR.001\", \"location\": \"ZWOLLE-002\", \"capacity\": 30, \"stock\": 10}")
                .when().post("/warehouse")
                .then()
                .statusCode(201);

        // Create a product with unique name
        Integer productId = given()
                .contentType(ContentType.JSON)
                .body("{\"name\": \"Product_Test_001\", \"stock\": 50}")
                .when().post("/product")
                .then()
                .statusCode(201)
                .extract().path("id");

        // Create a store with unique name
        Integer storeId = given()
                .contentType(ContentType.JSON)
                .body("{\"name\": \"Store_Test_001\", \"quantityProductsInStock\": 10}")
                .when().post("/store")
                .then()
                .statusCode(201)
                .extract().path("id");

        // Now assign product to warehouse for store
        given()
                .contentType(ContentType.JSON)
                .body("{\"warehouseBuCode\": \"TEST.WAR.001\", \"productId\": " + productId + ", \"storeId\": " + storeId + "}")
                .when().post("/warehouse-assignment")
                .then()
                .statusCode(201);
    }

    @Test
    public void testAssignmentWithInvalidWarehouse() {
        Integer productId = given()
                .contentType(ContentType.JSON)
                .body("{\"name\": \"Product_Invalid_WH\", \"stock\": 30}")
                .when().post("/product")
                .then()
                .statusCode(201)
                .extract().path("id");

        Integer storeId = given()
                .contentType(ContentType.JSON)
                .body("{\"name\": \"Store_Invalid_WH\", \"quantityProductsInStock\": 5}")
                .when().post("/store")
                .then()
                .statusCode(201)
                .extract().path("id");

        given()
                .contentType(ContentType.JSON)
                .body("{\"warehouseBuCode\": \"NONEXISTENT\", \"productId\": " + productId + ", \"storeId\": " + storeId + "}")
                .when().post("/warehouse-assignment")
                .then()
                .statusCode(400)
                .body(containsString("Warehouse not found"));
    }

    @Test
    public void testAssignmentWithInvalidProduct() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"businessUnitCode\": \"TEST.INV.PROD\", \"location\": \"HELMOND-001\", \"capacity\": 30, \"stock\": 10}")
                .when().post("/warehouse")
                .then()
                .statusCode(201);

        Integer storeId = given()
                .contentType(ContentType.JSON)
                .body("{\"name\": \"Store_Invalid_Prod\", \"quantityProductsInStock\": 5}")
                .when().post("/store")
                .then()
                .statusCode(201)
                .extract().path("id");

        given()
                .contentType(ContentType.JSON)
                .body("{\"warehouseBuCode\": \"TEST.INV.PROD\", \"productId\": 99999, \"storeId\": " + storeId + "}")
                .when().post("/warehouse-assignment")
                .then()
                .statusCode(400)
                .body(containsString("Product not found"));
    }

    @Test
    public void testAssignmentWithInvalidStore() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"businessUnitCode\": \"TEST.INV.STORE\", \"location\": \"AMSTERDAM-002\", \"capacity\": 30, \"stock\": 10}")
                .when().post("/warehouse")
                .then()
                .statusCode(201);

        Integer productId = given()
                .contentType(ContentType.JSON)
                .body("{\"name\": \"Product_Invalid_Store\", \"stock\": 30}")
                .when().post("/product")
                .then()
                .statusCode(201)
                .extract().path("id");

        given()
                .contentType(ContentType.JSON)
                .body("{\"warehouseBuCode\": \"TEST.INV.STORE\", \"productId\": " + productId + ", \"storeId\": 99999}")
                .when().post("/warehouse-assignment")
                .then()
                .statusCode(400)
                .body(containsString("Store not found"));
    }

    @Test
    public void testDuplicateAssignment() {
        given()
                .contentType(ContentType.JSON)
                .body("{\"businessUnitCode\": \"TEST.DUP.001\", \"location\": \"VETSBY-001\", \"capacity\": 30, \"stock\": 10}")
                .when().post("/warehouse")
                .then()
                .statusCode(201);

        Integer productId = given()
                .contentType(ContentType.JSON)
                .body("{\"name\": \"Product_Dup_Test\", \"stock\": 50}")
                .when().post("/product")
                .then()
                .statusCode(201)
                .extract().path("id");

        Integer storeId = given()
                .contentType(ContentType.JSON)
                .body("{\"name\": \"Store_Dup_Test\", \"quantityProductsInStock\": 10}")
                .when().post("/store")
                .then()
                .statusCode(201)
                .extract().path("id");

        // Create first assignment
        given()
                .contentType(ContentType.JSON)
                .body("{\"warehouseBuCode\": \"TEST.DUP.001\", \"productId\": " + productId + ", \"storeId\": " + storeId + "}")
                .when().post("/warehouse-assignment")
                .then()
                .statusCode(201);

        // Try to create duplicate
        given()
                .contentType(ContentType.JSON)
                .body("{\"warehouseBuCode\": \"TEST.DUP.001\", \"productId\": " + productId + ", \"storeId\": " + storeId + "}")
                .when().post("/warehouse-assignment")
                .then()
                .statusCode(400)
                .body(containsString("Assignment already exists"));
    }

    @Test
    public void testMaxTwoWarehousesPerProductStore() {
        // Create warehouses in locations that allow them
        given()
                .contentType(ContentType.JSON)
                .body("{\"businessUnitCode\": \"TEST.MAX2.W1\", \"location\": \"EINDHOVEN-001\", \"capacity\": 30, \"stock\": 10}")
                .when().post("/warehouse")
                .then()
                .statusCode(201);

        given()
                .contentType(ContentType.JSON)
                .body("{\"businessUnitCode\": \"TEST.MAX2.W2\", \"location\": \"AMSTERDAM-002\", \"capacity\": 30, \"stock\": 10}")
                .when().post("/warehouse")
                .then()
                .statusCode(201);

        given()
                .contentType(ContentType.JSON)
                .body("{\"businessUnitCode\": \"TEST.MAX2.W3\", \"location\": \"AMSTERDAM-001\", \"capacity\": 30, \"stock\": 10}")
                .when().post("/warehouse")
                .then()
                .statusCode(201);

        Integer productId = given()
                .contentType(ContentType.JSON)
                .body("{\"name\": \"Product_Max2_Test\", \"stock\": 50}")
                .when().post("/product")
                .then()
                .statusCode(201)
                .extract().path("id");

        Integer storeId = given()
                .contentType(ContentType.JSON)
                .body("{\"name\": \"Store_Max2_Test\", \"quantityProductsInStock\": 10}")
                .when().post("/store")
                .then()
                .statusCode(201)
                .extract().path("id");

        // First assignment - OK
        given()
                .contentType(ContentType.JSON)
                .body("{\"warehouseBuCode\": \"TEST.MAX2.W1\", \"productId\": " + productId + ", \"storeId\": " + storeId + "}")
                .when().post("/warehouse-assignment")
                .then()
                .statusCode(201);

        // Second assignment - OK
        given()
                .contentType(ContentType.JSON)
                .body("{\"warehouseBuCode\": \"TEST.MAX2.W2\", \"productId\": " + productId + ", \"storeId\": " + storeId + "}")
                .when().post("/warehouse-assignment")
                .then()
                .statusCode(201);

        // Third assignment - Should fail
        given()
                .contentType(ContentType.JSON)
                .body("{\"warehouseBuCode\": \"TEST.MAX2.W3\", \"productId\": " + productId + ", \"storeId\": " + storeId + "}")
                .when().post("/warehouse-assignment")
                .then()
                .statusCode(400)
                .body(containsString("maximum 2 warehouses"));
    }

    @Test
    public void testGetAllAssignments() {
        given()
                .when()
                .get("/warehouse-assignment")
                .then()
                .statusCode(200);
    }

    @Test
    public void testAssignmentWithArchivedWarehouse() {
        // Create a warehouse — AMSTERDAM-001 allows max 5 warehouses, plenty of room
        Integer warehouseId = given()
                .contentType(ContentType.JSON)
                .body("{\"businessUnitCode\": \"TEST.ARCH.001\", \"location\": \"AMSTERDAM-001\", \"capacity\": 10, \"stock\": 5}")
                .when().post("/warehouse")
                .then()
                .statusCode(201)
                .extract().path("id");

        // Archive it
        given()
                .when().delete("/warehouse/" + warehouseId)
                .then()
                .statusCode(204);

        Integer productId = given()
                .contentType(ContentType.JSON)
                .body("{\"name\": \"Product_Archived_WH\", \"stock\": 30}")
                .when().post("/product")
                .then()
                .statusCode(201)
                .extract().path("id");

        Integer storeId = given()
                .contentType(ContentType.JSON)
                .body("{\"name\": \"Store_Archived_WH\", \"quantityProductsInStock\": 5}")
                .when().post("/store")
                .then()
                .statusCode(201)
                .extract().path("id");

        // Assignment to archived warehouse should be rejected
        given()
                .contentType(ContentType.JSON)
                .body("{\"warehouseBuCode\": \"TEST.ARCH.001\", \"productId\": " + productId + ", \"storeId\": " + storeId + "}")
                .when().post("/warehouse-assignment")
                .then()
                .statusCode(400)
                .body(containsString("Warehouse is archived"));
    }
}
