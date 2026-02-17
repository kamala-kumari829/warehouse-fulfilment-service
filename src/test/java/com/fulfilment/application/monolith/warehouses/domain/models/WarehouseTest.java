package com.fulfilment.application.monolith.warehouses.domain.models;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class WarehouseTest {

    private Warehouse warehouse;

    @BeforeEach
    void setUp() {
        warehouse = new Warehouse();
    }

    @Test
    void testBusinessUnitCode() {
        warehouse.businessUnitCode = "WH001";
        assertEquals("WH001", warehouse.businessUnitCode);
    }

    @Test
    void testLocation() {
        warehouse.location = "New York";
        assertEquals("New York", warehouse.location);
    }

    @Test
    void testCapacity() {
        warehouse.capacity = 1000;
        assertEquals(1000, warehouse.capacity);
    }

    @Test
    void testStock() {
        warehouse.stock = 500;
        assertEquals(500, warehouse.stock);
    }

    @Test
    void testCreatedAt() {
        LocalDateTime now = LocalDateTime.now();
        warehouse.createdAt = now;
        assertEquals(now, warehouse.createdAt);
    }

    @Test
    void testArchivedAt() {
        LocalDateTime archivedTime = LocalDateTime.now();
        warehouse.archivedAt = archivedTime;
        assertEquals(archivedTime, warehouse.archivedAt);
    }

    @Test
    void testIsArchivedWhenArchivedAtIsNull() {
        warehouse.archivedAt = null;
        assertFalse(warehouse.isArchived());
    }

    @Test
    void testIsArchivedWhenArchivedAtIsSet() {
        warehouse.archivedAt = LocalDateTime.now();
        assertTrue(warehouse.isArchived());
    }

    @Test
    void testAllFieldsTogether() {
        LocalDateTime createdTime = LocalDateTime.now().minusDays(10);
        LocalDateTime archivedTime = LocalDateTime.now();

        warehouse.businessUnitCode = "WH999";
        warehouse.location = "Los Angeles";
        warehouse.capacity = 2000;
        warehouse.stock = 1500;
        warehouse.createdAt = createdTime;
        warehouse.archivedAt = archivedTime;

        assertEquals("WH999", warehouse.businessUnitCode);
        assertEquals("Los Angeles", warehouse.location);
        assertEquals(2000, warehouse.capacity);
        assertEquals(1500, warehouse.stock);
        assertEquals(createdTime, warehouse.createdAt);
        assertEquals(archivedTime, warehouse.archivedAt);
        assertTrue(warehouse.isArchived());
    }

    @Test
    void testWarehouseDefaultState() {
        assertNull(warehouse.businessUnitCode);
        assertNull(warehouse.location);
        assertNull(warehouse.capacity);
        assertNull(warehouse.stock);
        assertNull(warehouse.createdAt);
        assertNull(warehouse.archivedAt);
        assertFalse(warehouse.isArchived());
    }
}
