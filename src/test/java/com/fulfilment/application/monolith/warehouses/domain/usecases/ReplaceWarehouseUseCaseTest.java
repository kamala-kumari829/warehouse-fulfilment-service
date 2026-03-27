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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@QuarkusTest
class ReplaceWarehouseUseCaseTest {

    @Inject
    ReplaceWarehouseUseCase useCase;

    @InjectMock
    WarehouseStore warehouseStore;

    @InjectMock
    LocationResolver locationResolver;

    @Test
    void replace_success() {
        Warehouse oldWarehouse = new Warehouse();
        oldWarehouse.businessUnitCode = "BU001";
        oldWarehouse.location = "LOC001";
        oldWarehouse.stock = 20;

        Warehouse newWarehouse = new Warehouse();
        newWarehouse.businessUnitCode = "BU002";
        newWarehouse.location = "LOC001";
        newWarehouse.capacity = 30;
        newWarehouse.stock = 20;

        when(warehouseStore.findByBusinessUnitCode("BU001")).thenReturn(oldWarehouse);
        when(locationResolver.resolveByIdentifier("LOC001")).thenReturn(new Location("LOC001", 2, 100));

        // Act
        useCase.replace("BU001", newWarehouse);

        // Assert
        assertNotNull(oldWarehouse.archivedAt); // old warehouse should be archived
        verify(warehouseStore, times(1)).update(oldWarehouse);
        verify(warehouseStore, times(1)).create(newWarehouse);
    }

    @Test
    void replace_capacityTooLow_throwsException() {
        Warehouse oldWarehouse = new Warehouse();
        oldWarehouse.businessUnitCode = "BU001";
        oldWarehouse.location = "LOC001";
        oldWarehouse.stock = 50;

        Warehouse newWarehouse = new Warehouse();
        newWarehouse.capacity = 40;
        newWarehouse.stock = 50;
        newWarehouse.location = "LOC001";

        when(warehouseStore.findByBusinessUnitCode("BU001")).thenReturn(oldWarehouse);
        when(locationResolver.resolveByIdentifier("LOC001")).thenReturn(new Location("LOC001", 2, 100));

        WarehouseException ex = assertThrows(WarehouseException.class,
                () -> useCase.replace("BU001", newWarehouse));

        assertEquals("New warehouse capacity cannot hold old stock", ex.getMessage());
    }

    @Test
    void replace_stockMismatch_throwsException() {
        Warehouse oldWarehouse = new Warehouse();
        oldWarehouse.businessUnitCode = "BU001";
        oldWarehouse.location = "LOC001";
        oldWarehouse.stock = 20;

        Warehouse newWarehouse = new Warehouse();
        newWarehouse.capacity = 50;
        newWarehouse.stock = 10; // mismatch
        newWarehouse.location = "LOC001";

        when(warehouseStore.findByBusinessUnitCode("BU001")).thenReturn(oldWarehouse);
        when(locationResolver.resolveByIdentifier("LOC001")).thenReturn(new Location("LOC001", 2, 100));

        WarehouseException ex = assertThrows(WarehouseException.class,
                () -> useCase.replace("BU001", newWarehouse));

        assertEquals("Stock mismatch with old warehouse", ex.getMessage());
    }

    @Test
    void replace_noActiveWarehouse_throwsException() {
        when(warehouseStore.findByBusinessUnitCode("BU999")).thenReturn(null);

        Warehouse newWarehouse = new Warehouse();
        newWarehouse.capacity = 50;
        newWarehouse.stock = 20;
        newWarehouse.location = "LOC001";

        WarehouseException ex = assertThrows(WarehouseException.class,
                () -> useCase.replace("BU999", newWarehouse));

        assertEquals("No active warehouse found to replace", ex.getMessage());
    }

    @Test
    void replace_archivedWarehouse_throwsException() {
        Warehouse oldWarehouse = new Warehouse();
        oldWarehouse.businessUnitCode = "BU001";
        oldWarehouse.archivedAt = java.time.LocalDateTime.now();

        when(warehouseStore.findByBusinessUnitCode("BU001")).thenReturn(oldWarehouse);

        Warehouse newWarehouse = new Warehouse();
        newWarehouse.capacity = 50;
        newWarehouse.stock = 20;
        newWarehouse.location = "LOC001";

        WarehouseException ex = assertThrows(WarehouseException.class,
                () -> useCase.replace("BU001", newWarehouse));

        assertEquals("No active warehouse found to replace", ex.getMessage());
    }

    @Test
    void replace_invalidLocation_throwsException() {
        Warehouse oldWarehouse = new Warehouse();
        oldWarehouse.businessUnitCode = "BU001";
        oldWarehouse.stock = 20;

        Warehouse newWarehouse = new Warehouse();
        newWarehouse.capacity = 50;
        newWarehouse.stock = 20;
        newWarehouse.location = "INVALID";

        when(warehouseStore.findByBusinessUnitCode("BU001")).thenReturn(oldWarehouse);
        when(locationResolver.resolveByIdentifier("INVALID")).thenReturn(null);

        WarehouseException ex = assertThrows(WarehouseException.class,
                () -> useCase.replace("BU001", newWarehouse));

        assertEquals("Invalid location", ex.getMessage());
    }

    @Test
    void replace_negativeCapacity_throwsException() {
        Warehouse oldWarehouse = new Warehouse();
        oldWarehouse.businessUnitCode = "BU001";
        oldWarehouse.stock = 20;

        Warehouse newWarehouse = new Warehouse();
        newWarehouse.capacity = -1;
        newWarehouse.stock = 20;
        newWarehouse.location = "LOC001";

        when(warehouseStore.findByBusinessUnitCode("BU001")).thenReturn(oldWarehouse);

        WarehouseException ex = assertThrows(WarehouseException.class,
                () -> useCase.replace("BU001", newWarehouse));

        assertEquals("Warehouse capacity cannot be negative", ex.getMessage());
    }

    @Test
    void replace_negativeStock_throwsException() {
        Warehouse oldWarehouse = new Warehouse();
        oldWarehouse.businessUnitCode = "BU001";
        oldWarehouse.stock = 20;

        Warehouse newWarehouse = new Warehouse();
        newWarehouse.capacity = 50;
        newWarehouse.stock = -5;
        newWarehouse.location = "LOC001";

        when(warehouseStore.findByBusinessUnitCode("BU001")).thenReturn(oldWarehouse);

        WarehouseException ex = assertThrows(WarehouseException.class,
                () -> useCase.replace("BU001", newWarehouse));

        assertEquals("Warehouse stock cannot be negative", ex.getMessage());
    }
}
