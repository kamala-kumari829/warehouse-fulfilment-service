package com.fulfilment.application.monolith.warehouses.domain.models;

import com.fulfilment.application.monolith.products.adapters.database.ProductEntity;
import com.fulfilment.application.monolith.stores.adapters.database.StoreEntity;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WarehouseProductAssignmentTest {

    private DbWarehouse warehouse;
    private ProductEntity product;
    private StoreEntity store;

    @BeforeEach
    void setUp() {
        warehouse = new DbWarehouse();
        warehouse.id = 1L;
        warehouse.businessUnitCode = "WH001";

        product = new ProductEntity();
        product.id = 10L;
        product.name = "Test Product";

        store = new StoreEntity();
        store.id = 100L;
        store.name = "Test Store";
    }

    @Test
    void testDefaultConstructor() {
        WarehouseProductAssignment assignment = new WarehouseProductAssignment();
        assertNull(assignment.id);
        assertNull(assignment.warehouse);
        assertNull(assignment.product);
        assertNull(assignment.store);
    }

    @Test
    void testParameterizedConstructor() {
        WarehouseProductAssignment assignment = new WarehouseProductAssignment(warehouse, product, store);

        assertNull(assignment.id);
        assertEquals(warehouse, assignment.warehouse);
        assertEquals(product, assignment.product);
        assertEquals(store, assignment.store);
    }

    @Test
    void testSetWarehouse() {
        WarehouseProductAssignment assignment = new WarehouseProductAssignment();
        assignment.warehouse = warehouse;
        assertEquals(warehouse, assignment.warehouse);
        assertEquals(1L, assignment.warehouse.id);
    }

    @Test
    void testSetProduct() {
        WarehouseProductAssignment assignment = new WarehouseProductAssignment();
        assignment.product = product;
        assertEquals(product, assignment.product);
        assertEquals(10L, assignment.product.id);
    }

    @Test
    void testSetStore() {
        WarehouseProductAssignment assignment = new WarehouseProductAssignment();
        assignment.store = store;
        assertEquals(store, assignment.store);
        assertEquals(100L, assignment.store.id);
    }

    @Test
    void testSetId() {
        WarehouseProductAssignment assignment = new WarehouseProductAssignment();
        assignment.id = 999L;
        assertEquals(999L, assignment.id);
    }

    @Test
    void testAllFieldsTogether() {
        WarehouseProductAssignment assignment = new WarehouseProductAssignment(warehouse, product, store);
        assignment.id = 123L;

        assertEquals(123L, assignment.id);
        assertEquals("WH001", assignment.warehouse.businessUnitCode);
        assertEquals("Test Product", assignment.product.name);
        assertEquals("Test Store", assignment.store.name);
    }

    @Test
    void testMultipleAssignments() {
        WarehouseProductAssignment assignment1 = new WarehouseProductAssignment(warehouse, product, store);
        WarehouseProductAssignment assignment2 = new WarehouseProductAssignment(warehouse, product, store);

        assertNotSame(assignment1, assignment2);
        assertEquals(assignment1.warehouse, assignment2.warehouse);
        assertEquals(assignment1.product, assignment2.product);
        assertEquals(assignment1.store, assignment2.store);
    }

    @Test
    void testReplaceAssignmentFields() {
        WarehouseProductAssignment assignment = new WarehouseProductAssignment(warehouse, product, store);

        DbWarehouse newWarehouse = new DbWarehouse();
        newWarehouse.id = 2L;
        newWarehouse.businessUnitCode = "WH002";

        assignment.warehouse = newWarehouse;
        assertEquals(2L, assignment.warehouse.id);
        assertEquals("WH002", assignment.warehouse.businessUnitCode);
    }
}
