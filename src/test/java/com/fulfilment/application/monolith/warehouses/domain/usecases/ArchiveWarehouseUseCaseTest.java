package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ArchiveWarehouseUseCaseTest {

    WarehouseStore warehouseStore;
    ArchiveWarehouseUseCase useCase;

    @BeforeEach
    void setup() {
        warehouseStore = mock(WarehouseStore.class);
        useCase = new ArchiveWarehouseUseCase();
        useCase.warehouseStore = warehouseStore;
    }

    @Test
    void archive_success() {
        Warehouse warehouse = new Warehouse();
        useCase.archive(warehouse);

        assertNotNull(warehouse.archivedAt);
        verify(warehouseStore, times(1)).update(warehouse);
    }

    @Test
    void archive_setsArchivedAtToApproximatelyNow() {
        Warehouse warehouse = new Warehouse();
        LocalDateTime before = LocalDateTime.now();
        useCase.archive(warehouse);
        LocalDateTime after = LocalDateTime.now();

        assertNotNull(warehouse.archivedAt);
        assertFalse(warehouse.archivedAt.isBefore(before));
        assertFalse(warehouse.archivedAt.isAfter(after));
    }

    @Test
    void archive_updatesWarehouseInStore() {
        Warehouse warehouse = new Warehouse();
        warehouse.businessUnitCode = "BU001";

        useCase.archive(warehouse);

        verify(warehouseStore, times(1)).update(warehouse);
        verifyNoMoreInteractions(warehouseStore);
    }
}
