package com.fulfilment.application.monolith.warehouses.adapters.database;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class WarehouseEntityUnitTest {

    @Test
    void testDefaultConstructor() {
        // When
        WarehouseEntity entity = new WarehouseEntity();

        // Then
        assertNotNull(entity);
        assertNull(entity.id);
        assertNull(entity.businessUnitCode);
        assertNull(entity.location);
        assertNull(entity.capacity);
        assertNull(entity.stock);
        assertNull(entity.createdAt);
        assertNull(entity.archivedAt);
    }

    @Test
    void testSetAndGetProperties() {
        // Given
        WarehouseEntity entity = new WarehouseEntity();
        LocalDateTime now = LocalDateTime.now();

        // When
        entity.id = 100L;
        entity.businessUnitCode = "WH001";
        entity.location = "DELHI";
        entity.capacity = 1000;
        entity.stock = 500;
        entity.createdAt = now;
        entity.archivedAt = null;

        // Then
        assertEquals(100L, entity.id);
        assertEquals("WH001", entity.businessUnitCode);
        assertEquals("DELHI", entity.location);
        assertEquals(1000, entity.capacity);
        assertEquals(500, entity.stock);
        assertEquals(now, entity.createdAt);
        assertNull(entity.archivedAt);
    }

    @Test
    void testSetArchivedAt() {
        // Given
        WarehouseEntity entity = new WarehouseEntity();
        LocalDateTime archivedTime = LocalDateTime.now();

        // When
        entity.archivedAt = archivedTime;

        // Then
        assertEquals(archivedTime, entity.archivedAt);
    }

    @Test
    void testNullValues() {
        // Given
        WarehouseEntity entity = new WarehouseEntity();

        // When
        entity.businessUnitCode = null;
        entity.location = null;
        entity.capacity = null;
        entity.stock = null;

        // Then
        assertNull(entity.businessUnitCode);
        assertNull(entity.location);
        assertNull(entity.capacity);
        assertNull(entity.stock);
    }

    @Test
    void testZeroCapacity() {
        // Given
        WarehouseEntity entity = new WarehouseEntity();

        // When
        entity.capacity = 0;
        entity.stock = 0;

        // Then
        assertEquals(0, entity.capacity);
        assertEquals(0, entity.stock);
    }

    @Test
    void testNegativeValues() {
        // Given
        WarehouseEntity entity = new WarehouseEntity();

        // When
        entity.capacity = -100;
        entity.stock = -50;

        // Then
        assertEquals(-100, entity.capacity);
        assertEquals(-50, entity.stock);
    }

    @Test
    void testMultipleInstances() {
        // When
        WarehouseEntity entity1 = new WarehouseEntity();
        entity1.id = 1L;
        entity1.businessUnitCode = "WH001";

        WarehouseEntity entity2 = new WarehouseEntity();
        entity2.id = 2L;
        entity2.businessUnitCode = "WH002";

        // Then
        assertNotEquals(entity1.id, entity2.id);
        assertNotEquals(entity1.businessUnitCode, entity2.businessUnitCode);
    }
}
