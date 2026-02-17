package com.fulfilment.application.monolith.warehouses.adapters.database;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class WarehouseEntityIntegrationTest {

    @Inject
    EntityManager em;

    @Test
    @Transactional
    void testPersistAndRetrieveWarehouseEntity() {
        // Given
        WarehouseEntity entity = new WarehouseEntity();
        entity.businessUnitCode = "WH-TEST-001";
        entity.location = "DELHI";
        entity.capacity = 5000;
        entity.stock = 2500;
        entity.createdAt = LocalDateTime.now();
        entity.archivedAt = null;

        // When
        em.persist(entity);
        em.flush();
        em.clear();

        // Then
        WarehouseEntity retrieved = em.find(WarehouseEntity.class, entity.id);
        assertNotNull(retrieved);
        assertNotNull(retrieved.id);
        assertEquals("WH-TEST-001", retrieved.businessUnitCode);
        assertEquals("DELHI", retrieved.location);
        assertEquals(5000, retrieved.capacity);
        assertEquals(2500, retrieved.stock);
        assertNotNull(retrieved.createdAt);
        assertNull(retrieved.archivedAt);
    }

    @Test
    @Transactional
    void testUpdateWarehouseEntity() {
        // Given
        WarehouseEntity entity = new WarehouseEntity();
        entity.businessUnitCode = "WH-TEST-002";
        entity.location = "MUMBAI";
        entity.capacity = 3000;
        entity.stock = 1000;
        entity.createdAt = LocalDateTime.now();

        em.persist(entity);
        em.flush();

        // When
        entity.stock = 1500;
        entity.capacity = 3500;
        em.merge(entity);
        em.flush();
        em.clear();

        // Then
        WarehouseEntity retrieved = em.find(WarehouseEntity.class, entity.id);
        assertEquals(1500, retrieved.stock);
        assertEquals(3500, retrieved.capacity);
    }

    @Test
    @Transactional
    void testArchiveWarehouseEntity() {
        // Given
        WarehouseEntity entity = new WarehouseEntity();
        entity.businessUnitCode = "WH-TEST-003";
        entity.location = "DELHI";
        entity.capacity = 2000;
        entity.stock = 500;
        entity.createdAt = LocalDateTime.now();
        entity.archivedAt = null;

        em.persist(entity);
        em.flush();

        // When
        LocalDateTime archivedTime = LocalDateTime.now();
        entity.archivedAt = archivedTime;
        em.merge(entity);
        em.flush();
        em.clear();

        // Then
        WarehouseEntity retrieved = em.find(WarehouseEntity.class, entity.id);
        assertNotNull(retrieved.archivedAt);
        assertTrue(retrieved.archivedAt.isEqual(archivedTime) || retrieved.archivedAt.isAfter(archivedTime.minusSeconds(1)));
    }
}
