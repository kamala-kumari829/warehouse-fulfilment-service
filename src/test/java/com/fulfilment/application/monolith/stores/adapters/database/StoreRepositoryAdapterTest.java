package com.fulfilment.application.monolith.stores.adapters.database;

import com.fulfilment.application.monolith.stores.domain.models.Store;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.panache.common.Sort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StoreRepositoryAdapterTest {

    @Spy
    private StoreRepositoryAdapter adapter;

    @Mock
    private PanacheQuery<StoreEntity> query;

    @Test
    void testPersistStore() {
        // Given
        Store store = new Store();
        store.name = "Test Store";
        store.quantityProductsInStock = 100;

        // Mock persist to set ID
        doAnswer(invocation -> {
            StoreEntity entity = invocation.getArgument(0);
            entity.id = 1L;
            return null;
        }).when(adapter).persist(any(StoreEntity.class));

        // When
        ((com.fulfilment.application.monolith.stores.domain.ports.StoreRepository) adapter).persist(store);

        // Then
        assertNotNull(store.id, "ID should be populated after persist");
        assertEquals(1L, store.id);
        verify(adapter, times(1)).persist(any(StoreEntity.class));
    }

    @Test
    void testPersistNullStore() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> ((com.fulfilment.application.monolith.stores.domain.ports.StoreRepository) adapter).persist(null)
        );
        assertEquals("Store cannot be null", exception.getMessage());
    }

    @Test
    void testGetAllStores() {
        // Given
        StoreEntity entity1 = new StoreEntity();
        entity1.id = 1L;
        entity1.name = "Alpha Store";
        entity1.quantityProductsInStock = 20;

        StoreEntity entity2 = new StoreEntity();
        entity2.id = 2L;
        entity2.name = "Zulu Store";
        entity2.quantityProductsInStock = 10;

        doReturn(Arrays.asList(entity1, entity2)).when(adapter).listAll(any(Sort.class));

        // When
        List<Store> stores = adapter.getAllStores();

        // Then
        assertEquals(2, stores.size());
        assertEquals("Alpha Store", stores.get(0).name);
        assertEquals("Zulu Store", stores.get(1).name);
        verify(adapter).listAll(any(Sort.class));
    }

    @Test
    void testGetByIdExisting() {
        // Given
        StoreEntity entity = new StoreEntity();
        entity.id = 1L;
        entity.name = "Find Me Store";
        entity.quantityProductsInStock = 50;

        when(query.firstResult()).thenReturn(entity);
        doReturn(query).when(adapter).find(eq("id"), eq(1L));

        // When
        Store found = adapter.getById(1L);

        // Then
        assertNotNull(found);
        assertEquals("Find Me Store", found.name);
        assertEquals(50, found.quantityProductsInStock);
        verify(adapter).find("id", 1L);
    }

    @Test
    void testGetByIdNonExistent() {
        // Given
        when(query.firstResult()).thenReturn(null);
        doReturn(query).when(adapter).find(eq("id"), eq(99999L));

        // When
        Store found = adapter.getById(99999L);

        // Then
        assertNull(found, "Should return null for non-existent ID");
        verify(adapter).find("id", 99999L);
    }

    @Test
    void testUpdateStore() {
        // Given
        Store store = new Store();
        store.id = 1L;
        store.name = "Updated Store";
        store.quantityProductsInStock = 15;

        StoreEntity entity = new StoreEntity();
        entity.id = 1L;
        entity.name = "Original Store";

        when(query.firstResult()).thenReturn(entity);
        doReturn(query).when(adapter).find(eq("id"), eq(1L));

        // When
        adapter.update(store);

        // Then
        assertEquals("Updated Store", entity.name);
        assertEquals(15, entity.quantityProductsInStock);
        verify(adapter).find("id", 1L);
    }

    @Test
    void testUpdateNullStore() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> adapter.update(null)
        );
        assertEquals("Store and store ID cannot be null", exception.getMessage());
    }

    @Test
    void testUpdateStoreWithNullId() {
        // Given
        Store store = new Store();
        store.name = "No ID";
        store.id = null;

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> adapter.update(store)
        );
        assertEquals("Store and store ID cannot be null", exception.getMessage());
    }

    @Test
    void testUpdateNonExistentStore() {
        // Given
        Store store = new Store();
        store.id = 99999L;
        store.name = "Ghost Store";

        when(query.firstResult()).thenReturn(null);
        doReturn(query).when(adapter).find(eq("id"), eq(99999L));

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> adapter.update(store)
        );
        assertTrue(exception.getMessage().contains("Store not found"));
    }

    @Test
    void testDeleteStore() {
        // Given
        Store store = new Store();
        store.id = 1L;
        store.name = "Delete Me";
        store.quantityProductsInStock = 10;

        StoreEntity entity = new StoreEntity();
        entity.id = 1L;

        when(query.firstResult()).thenReturn(entity);
        doReturn(query).when(adapter).find(eq("id"), eq(1L));
        doNothing().when(adapter).delete(any(StoreEntity.class));

        // When
        ((com.fulfilment.application.monolith.stores.domain.ports.StoreRepository) adapter).delete(store);

        // Then
        verify(adapter, times(1)).delete(any(StoreEntity.class));
    }

    @Test
    void testDeleteNullStore() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> ((com.fulfilment.application.monolith.stores.domain.ports.StoreRepository) adapter).delete(null)
        );
        assertEquals("Store and store ID cannot be null", exception.getMessage());
    }

    @Test
    void testDeleteStoreWithNullId() {
        // Given
        Store store = new Store();
        store.name = "No ID";
        store.id = null;

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> ((com.fulfilment.application.monolith.stores.domain.ports.StoreRepository) adapter).delete(store)
        );
        assertEquals("Store and store ID cannot be null", exception.getMessage());
    }

    @Test
    void testDeleteNonExistentStoreIdempotent() {
        // Given
        Store store = new Store();
        store.id = 99999L;
        store.name = "Ghost Store";

        when(query.firstResult()).thenReturn(null);
        doReturn(query).when(adapter).find(eq("id"), eq(99999L));

        // When & Then - should not throw exception (idempotent)
        assertDoesNotThrow(() -> ((com.fulfilment.application.monolith.stores.domain.ports.StoreRepository) adapter).delete(store));
    }

    @Test
    void testGetAllStoresEmpty() {
        // Given
        doReturn(List.of()).when(adapter).listAll(any(Sort.class));

        // When
        List<Store> stores = adapter.getAllStores();

        // Then
        assertNotNull(stores);
        assertTrue(stores.isEmpty());
    }
}
