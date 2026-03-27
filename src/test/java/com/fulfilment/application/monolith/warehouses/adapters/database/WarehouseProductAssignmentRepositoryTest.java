package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.WarehouseProductAssignment;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WarehouseProductAssignmentRepositoryTest {

    @Spy
    private WarehouseProductAssignmentRepository repository;

    @Test
    void findByStoreAndProduct_returnsResultsFromQuery() {
        doReturn(List.of()).when(repository).list(eq("store.id = ?1 and product.id = ?2"), eq(1L), eq(2L));

        List<WarehouseProductAssignment> result = repository.findByStoreAndProduct(1L, 2L);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(repository).list("store.id = ?1 and product.id = ?2", 1L, 2L);
    }

    @Test
    void findByStore_returnsResultsFromQuery() {
        doReturn(List.of()).when(repository).list(eq("store.id = ?1"), eq(1L));

        List<WarehouseProductAssignment> result = repository.findByStore(1L);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(repository).list("store.id = ?1", 1L);
    }

    @Test
    void findByWarehouse_returnsResultsFromQuery() {
        doReturn(List.of()).when(repository).list(eq("warehouse.id = ?1"), eq(1L));

        List<WarehouseProductAssignment> result = repository.findByWarehouse(1L);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(repository).list("warehouse.id = ?1", 1L);
    }

    @Test
    void findByWarehouseAndStore_returnsResultsFromQuery() {
        doReturn(List.of()).when(repository).list(eq("warehouse.id = ?1 and store.id = ?2"), eq(1L), eq(2L));

        List<WarehouseProductAssignment> result = repository.findByWarehouseAndStore(1L, 2L);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(repository).list("warehouse.id = ?1 and store.id = ?2", 1L, 2L);
    }
}
