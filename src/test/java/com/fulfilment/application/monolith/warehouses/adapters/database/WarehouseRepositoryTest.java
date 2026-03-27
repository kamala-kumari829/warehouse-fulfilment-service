package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WarehouseRepositoryTest {

    @Spy
    private WarehouseRepository repository;

    @Mock
    private PanacheQuery<DbWarehouse> query;

    @Test
    void testGetAll() {
        // Given
        DbWarehouse entity1 = new DbWarehouse();
        entity1.id = 1L;
        entity1.businessUnitCode = "WH001";
        entity1.location = "New York";
        entity1.capacity = 1000;
        entity1.stock = 500;

        DbWarehouse entity2 = new DbWarehouse();
        entity2.id = 2L;
        entity2.businessUnitCode = "WH002";
        entity2.location = "Los Angeles";
        entity2.capacity = 2000;
        entity2.stock = 800;

        doReturn(Arrays.asList(entity1, entity2)).when(repository).listAll();

        // When
        List<Warehouse> warehouses = repository.getAll();

        // Then
        assertEquals(2, warehouses.size());
        assertEquals("WH001", warehouses.get(0).businessUnitCode);
        assertEquals("WH002", warehouses.get(1).businessUnitCode);
        verify(repository).listAll();
    }

    @Test
    void testCreate() {
        // Given
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "WH003";
        warehouse.location = "Chicago";
        warehouse.capacity = 1500;
        warehouse.stock = 300;
        warehouse.createdAt = LocalDateTime.now();

        doNothing().when(repository).persist(any(DbWarehouse.class));

        // When
        repository.create(warehouse);

        // Then
        verify(repository, times(1)).persist(any(DbWarehouse.class));
    }

    @Test
    void testUpdate() {
        // Given
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "WH001";
        warehouse.capacity = 2500;
        warehouse.stock = 1200;

        DbWarehouse entity = new DbWarehouse();
        entity.businessUnitCode = "WH001";
        entity.capacity = 1000;
        entity.stock = 500;

        when(query.firstResult()).thenReturn(entity);
        doReturn(query).when(repository).find(eq("businessUnitCode"), eq("WH001"));

        // When
        repository.update(warehouse);

        // Then
        assertEquals(2500, entity.capacity);
        assertEquals(1200, entity.stock);
        verify(repository).find("businessUnitCode", "WH001");
    }

    @Test
    void testUpdateNonExistent() {
        // Given
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "WH999";
        warehouse.capacity = 2500;

        when(query.firstResult()).thenReturn(null);
        doReturn(query).when(repository).find(eq("businessUnitCode"), eq("WH999"));

        // When - should not throw exception
        assertDoesNotThrow(() -> repository.update(warehouse));

        // Then
        verify(repository).find("businessUnitCode", "WH999");
    }

    @Test
    void testRemove() {
        // Given
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "WH001";

        DbWarehouse entity = new DbWarehouse();
        entity.businessUnitCode = "WH001";

        when(query.firstResult()).thenReturn(entity);
        doReturn(query).when(repository).find(eq("businessUnitCode"), eq("WH001"));
        doNothing().when(repository).delete(any(DbWarehouse.class));

        // When
        repository.remove(warehouse);

        // Then
        verify(repository).delete(entity);
    }

    @Test
    void testRemoveNonExistent() {
        // Given
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "WH999";

        when(query.firstResult()).thenReturn(null);
        doReturn(query).when(repository).find(eq("businessUnitCode"), eq("WH999"));

        // When - should not throw exception (idempotent)
        assertDoesNotThrow(() -> repository.remove(warehouse));

        // Then
        verify(repository, never()).delete(any(DbWarehouse.class));
    }

    @Test
    void testFindByBusinessUnitCodeExists() {
        // Given
        DbWarehouse entity = new DbWarehouse();
        entity.businessUnitCode = "WH001";
        entity.location = "New York";
        entity.capacity = 1000;

        when(query.firstResult()).thenReturn(entity);
        doReturn(query).when(repository).find(eq("businessUnitCode"), eq("WH001"));

        // When
        Warehouse found = repository.findByBusinessUnitCode("WH001");

        // Then
        assertNotNull(found);
        assertEquals("WH001", found.businessUnitCode);
        assertEquals("New York", found.location);
        verify(repository).find("businessUnitCode", "WH001");
    }

    @Test
    void testFindByBusinessUnitCodeNotExists() {
        // Given
        when(query.firstResult()).thenReturn(null);
        doReturn(query).when(repository).find(eq("businessUnitCode"), eq("WH999"));

        // When
        Warehouse found = repository.findByBusinessUnitCode("WH999");

        // Then
        assertNull(found);
        verify(repository).find("businessUnitCode", "WH999");
    }

    @Test
    void testGetAllEmpty() {
        // Given
        doReturn(List.of()).when(repository).listAll();

        // When
        List<Warehouse> warehouses = repository.getAll();

        // Then
        assertNotNull(warehouses);
        assertTrue(warehouses.isEmpty());
    }

    @Test
    void testArchiveWarehouse() {
        // Given
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "WH001";
        warehouse.capacity = 1000;
        warehouse.stock = 500;
        warehouse.archivedAt = LocalDateTime.now();

        DbWarehouse entity = new DbWarehouse();
        entity.businessUnitCode = "WH001";
        entity.archivedAt = null;

        when(query.firstResult()).thenReturn(entity);
        doReturn(query).when(repository).find(eq("businessUnitCode"), eq("WH001"));

        // When
        repository.update(warehouse);

        // Then
        assertNotNull(entity.archivedAt);
        verify(repository).find("businessUnitCode", "WH001");
    }

    @Test
    void testFindDbWarehouseByBusinessUnitCodeExists() {
        // Given
        DbWarehouse entity = new DbWarehouse();
        entity.businessUnitCode = "WH001";
        entity.location = "Amsterdam";
        entity.capacity = 500;

        when(query.firstResult()).thenReturn(entity);
        doReturn(query).when(repository).find(eq("businessUnitCode"), eq("WH001"));

        // When
        DbWarehouse found = repository.findDbWarehouseByBusinessUnitCode("WH001");

        // Then
        assertNotNull(found);
        assertEquals("WH001", found.businessUnitCode);
        verify(repository).find("businessUnitCode", "WH001");
    }

    @Test
    void testFindDbWarehouseByBusinessUnitCodeNotExists() {
        // Given
        when(query.firstResult()).thenReturn(null);
        doReturn(query).when(repository).find(eq("businessUnitCode"), eq("WH999"));

        // When
        DbWarehouse found = repository.findDbWarehouseByBusinessUnitCode("WH999");

        // Then
        assertNull(found);
    }

    @Test
    void testFindWarehouseByIdExists() {
        // Given
        DbWarehouse entity = new DbWarehouse();
        entity.id = 42L;
        entity.businessUnitCode = "WH042";
        entity.location = "Rotterdam";
        entity.capacity = 800;
        entity.stock = 200;

        when(query.firstResult()).thenReturn(entity);
        doReturn(query).when(repository).find(eq("id"), eq(42L));

        // When
        Warehouse found = repository.findWarehouseById(42L);

        // Then
        assertNotNull(found);
        assertEquals("WH042", found.businessUnitCode);
        assertEquals(42L, found.id);
        verify(repository).find("id", 42L);
    }

    @Test
    void testFindWarehouseByIdNotExists() {
        // Given
        when(query.firstResult()).thenReturn(null);
        doReturn(query).when(repository).find(eq("id"), eq(99L));

        // When
        Warehouse found = repository.findWarehouseById(99L);

        // Then
        assertNull(found);
    }
}
