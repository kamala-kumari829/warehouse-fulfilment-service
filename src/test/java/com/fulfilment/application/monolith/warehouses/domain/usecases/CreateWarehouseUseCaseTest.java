package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.exceptions.WarehouseException;
import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@QuarkusTest
class CreateWarehouseUseCaseTest {

    @Inject
    CreateWarehouseUseCase useCase;

    @InjectMock
    WarehouseStore warehouseStore;

    @InjectMock
    LocationResolver locationResolver;

    @Test
    void create_success() {
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "BU001";
        warehouse.location = "LOC001";
        warehouse.capacity = 50;
        warehouse.stock = 20;

        when(warehouseStore.findByBusinessUnitCode("BU001")).thenReturn(null);
        when(locationResolver.resolveByIdentifier("LOC001")).thenReturn(new Location("LOC001", 2, 100));
        when(warehouseStore.getAll()).thenReturn(Collections.emptyList());

        // Act
        useCase.create(warehouse);

        // Assert
        verify(warehouseStore, times(1)).create(warehouse);
        assertNotNull(warehouse.createdAt);
    }

    @Test
    void create_duplicateBUCode_throwsException() {
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "BU001";
        warehouse.location = "LOC001";
        warehouse.capacity = 50;

        when(warehouseStore.findByBusinessUnitCode("BU001")).thenReturn(new Warehouse());

        WarehouseException ex = assertThrows(WarehouseException.class, () -> useCase.create(warehouse));
        assertEquals("Business unit code already exists", ex.getMessage());
    }

    @Test
    void create_invalidLocation_throwsException() {
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "BU001";
        warehouse.location = "INVALID";
        warehouse.capacity = 50;

        when(warehouseStore.findByBusinessUnitCode("BU001")).thenReturn(null);
        when(locationResolver.resolveByIdentifier("INVALID")).thenReturn(null);

        WarehouseException ex = assertThrows(WarehouseException.class, () -> useCase.create(warehouse));
        assertEquals("Invalid location", ex.getMessage());
    }

    @Test
    void create_maxWarehousesReachedAtLocation_throwsException() {
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "BU003";
        warehouse.location = "LOC001";
        warehouse.capacity = 50;

        Warehouse w1 = new Warehouse();
        w1.location = "LOC001";
        w1.capacity = 30;
        w1.archivedAt = null;

        Warehouse w2 = new Warehouse();
        w2.location = "LOC001";
        w2.capacity = 30;
        w2.archivedAt = null;

        when(warehouseStore.findByBusinessUnitCode("BU003")).thenReturn(null);
        when(locationResolver.resolveByIdentifier("LOC001")).thenReturn(new Location("LOC001", 2, 100));
        when(warehouseStore.getAll()).thenReturn(java.util.List.of(w1, w2));

        WarehouseException ex = assertThrows(WarehouseException.class, () -> useCase.create(warehouse));
        assertEquals("Max warehouses reached for location", ex.getMessage());
    }

    @Test
    void create_capacityExceedsLocationMax_throwsException() {
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "BU004";
        warehouse.location = "LOC001";
        warehouse.capacity = 60;

        Warehouse existing = new Warehouse();
        existing.location = "LOC001";
        existing.capacity = 50;
        existing.archivedAt = null;

        when(warehouseStore.findByBusinessUnitCode("BU004")).thenReturn(null);
        when(locationResolver.resolveByIdentifier("LOC001")).thenReturn(new Location("LOC001", 3, 100));
        when(warehouseStore.getAll()).thenReturn(java.util.List.of(existing));

        WarehouseException ex = assertThrows(WarehouseException.class, () -> useCase.create(warehouse));
        assertEquals("Warehouse capacity exceeds location max capacity", ex.getMessage());
    }

    @Test
    void create_capacityCannotHoldStock_throwsException() {
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "BU005";
        warehouse.location = "LOC001";
        warehouse.capacity = 30;
        warehouse.stock = 40;

        when(warehouseStore.findByBusinessUnitCode("BU005")).thenReturn(null);
        when(locationResolver.resolveByIdentifier("LOC001")).thenReturn(new Location("LOC001", 2, 100));
        when(warehouseStore.getAll()).thenReturn(Collections.emptyList());

        WarehouseException ex = assertThrows(WarehouseException.class, () -> useCase.create(warehouse));
        assertEquals("Warehouse capacity cannot hold its own stock", ex.getMessage());
    }

    @Test
    void create_archivedWarehousesNotCountedForLocation() {
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "BU006";
        warehouse.location = "LOC001";
        warehouse.capacity = 30;
        warehouse.stock = 20;

        Warehouse archived = new Warehouse();
        archived.location = "LOC001";
        archived.capacity = 30;
        archived.archivedAt = java.time.LocalDateTime.now();

        when(warehouseStore.findByBusinessUnitCode("BU006")).thenReturn(null);
        when(locationResolver.resolveByIdentifier("LOC001")).thenReturn(new Location("LOC001", 1, 100));
        when(warehouseStore.getAll()).thenReturn(java.util.List.of(archived));

        useCase.create(warehouse);

        verify(warehouseStore, times(1)).create(warehouse);
    }

    @Test
    void create_negativeCapacity_throwsException() {
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "BU007";
        warehouse.location = "LOC001";
        warehouse.capacity = -10;
        warehouse.stock = 0;

        when(warehouseStore.findByBusinessUnitCode("BU007")).thenReturn(null);

        WarehouseException ex = assertThrows(WarehouseException.class, () -> useCase.create(warehouse));
        assertEquals("Warehouse capacity cannot be negative", ex.getMessage());
    }

    @Test
    void create_negativeStock_throwsException() {
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "BU008";
        warehouse.location = "LOC001";
        warehouse.capacity = 50;
        warehouse.stock = -5;

        when(warehouseStore.findByBusinessUnitCode("BU008")).thenReturn(null);

        WarehouseException ex = assertThrows(WarehouseException.class, () -> useCase.create(warehouse));
        assertEquals("Warehouse stock cannot be negative", ex.getMessage());
    }
}
