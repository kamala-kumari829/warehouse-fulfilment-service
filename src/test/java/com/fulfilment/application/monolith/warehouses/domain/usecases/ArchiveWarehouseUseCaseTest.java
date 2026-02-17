package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertNotNull;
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
}
