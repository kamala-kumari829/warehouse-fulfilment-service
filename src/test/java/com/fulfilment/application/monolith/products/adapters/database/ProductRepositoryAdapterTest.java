package com.fulfilment.application.monolith.products.adapters.database;

import com.fulfilment.application.monolith.products.domain.models.Product;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.panache.common.Sort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductRepositoryAdapterTest {

    @Spy
    private ProductRepositoryAdapter adapter;

    @Mock
    private PanacheQuery<ProductEntity> query;

    @Test
    void testPersistProduct() {
        // Given
        Product product = new Product();
        product.name = "Test Product";
        product.description = "Test Description";
        product.price = new BigDecimal("99.99");
        product.stock = 100;

        // Mock persist to set ID
        doAnswer(invocation -> {
            ProductEntity entity = invocation.getArgument(0);
            entity.id = 1L;
            return null;
        }).when(adapter).persist(any(ProductEntity.class));

        // When
        ((com.fulfilment.application.monolith.products.domain.ports.ProductStore) adapter).persist(product);

        // Then
        assertNotNull(product.id, "ID should be populated after persist");
        assertEquals(1L, product.id);
        verify(adapter, times(1)).persist(any(ProductEntity.class));
    }

    @Test
    void testPersistNullProduct() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> ((com.fulfilment.application.monolith.products.domain.ports.ProductStore) adapter).persist(null)
        );
        assertEquals("Product cannot be null", exception.getMessage());
    }

    @Test
    void testGetAllProducts() {
        // Given
        ProductEntity entity1 = new ProductEntity();
        entity1.id = 1L;
        entity1.name = "Alpha Product";
        entity1.stock = 20;

        ProductEntity entity2 = new ProductEntity();
        entity2.id = 2L;
        entity2.name = "Zulu Product";
        entity2.stock = 10;

        doReturn(Arrays.asList(entity1, entity2)).when(adapter).listAll(any(Sort.class));

        // When
        List<Product> products = adapter.getAllProducts();

        // Then
        assertEquals(2, products.size());
        assertEquals("Alpha Product", products.get(0).name);
        assertEquals("Zulu Product", products.get(1).name);
        verify(adapter).listAll(any(Sort.class));
    }

    @Test
    void testGetByIdExisting() {
        // Given
        ProductEntity entity = new ProductEntity();
        entity.id = 1L;
        entity.name = "Find Me";
        entity.stock = 50;

        when(query.firstResult()).thenReturn(entity);
        doReturn(query).when(adapter).find(eq("id"), eq(1L));

        // When
        Product found = adapter.getById(1L);

        // Then
        assertNotNull(found);
        assertEquals("Find Me", found.name);
        assertEquals(50, found.stock);
        verify(adapter).find("id", 1L);
    }

    @Test
    void testGetByIdNonExistent() {
        // Given
        when(query.firstResult()).thenReturn(null);
        doReturn(query).when(adapter).find(eq("id"), eq(99999L));

        // When
        Product found = adapter.getById(99999L);

        // Then
        assertNull(found, "Should return null for non-existent ID");
        verify(adapter).find("id", 99999L);
    }

    @Test
    void testUpdateProduct() {
        // Given
        Product product = new Product();
        product.id = 1L;
        product.name = "Updated Name";
        product.description = "Updated Desc";
        product.price = new BigDecimal("20.00");
        product.stock = 15;

        ProductEntity entity = new ProductEntity();
        entity.id = 1L;
        entity.name = "Original Name";

        when(query.firstResult()).thenReturn(entity);
        doReturn(query).when(adapter).find(eq("id"), eq(1L));

        // When
        adapter.update(product);

        // Then
        assertEquals("Updated Name", entity.name);
        assertEquals("Updated Desc", entity.description);
        assertEquals(0, new BigDecimal("20.00").compareTo(entity.price));
        assertEquals(15, entity.stock);
        verify(adapter).find("id", 1L);
    }

    @Test
    void testUpdateNullProduct() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> adapter.update(null)
        );
        assertEquals("Product and product ID cannot be null", exception.getMessage());
    }

    @Test
    void testUpdateProductWithNullId() {
        // Given
        Product product = new Product();
        product.name = "No ID";
        product.id = null;

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> adapter.update(product)
        );
        assertEquals("Product and product ID cannot be null", exception.getMessage());
    }

    @Test
    void testUpdateNonExistentProduct() {
        // Given
        Product product = new Product();
        product.id = 99999L;
        product.name = "Ghost Product";

        when(query.firstResult()).thenReturn(null);
        doReturn(query).when(adapter).find(eq("id"), eq(99999L));

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> adapter.update(product)
        );
        assertTrue(exception.getMessage().contains("Product not found"));
    }

    @Test
    void testDeleteProduct() {
        // Given
        Product product = new Product();
        product.id = 1L;
        product.name = "Delete Me";
        product.stock = 10;

        ProductEntity entity = new ProductEntity();
        entity.id = 1L;

        when(query.firstResult()).thenReturn(entity);
        doReturn(query).when(adapter).find(eq("id"), eq(1L));
        doNothing().when(adapter).delete(any(ProductEntity.class));

        // When
        ((com.fulfilment.application.monolith.products.domain.ports.ProductStore) adapter).delete(product);

        // Then
        verify(adapter, times(1)).delete(any(ProductEntity.class));
    }

    @Test
    void testDeleteNullProduct() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> ((com.fulfilment.application.monolith.products.domain.ports.ProductStore) adapter).delete(null)
        );
        assertEquals("Product and product ID cannot be null", exception.getMessage());
    }

    @Test
    void testDeleteProductWithNullId() {
        // Given
        Product product = new Product();
        product.name = "No ID";
        product.id = null;

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> ((com.fulfilment.application.monolith.products.domain.ports.ProductStore) adapter).delete(product)
        );
        assertEquals("Product and product ID cannot be null", exception.getMessage());
    }

    @Test
    void testDeleteNonExistentProductIdempotent() {
        // Given
        Product product = new Product();
        product.id = 99999L;
        product.name = "Ghost Product";

        when(query.firstResult()).thenReturn(null);
        doReturn(query).when(adapter).find(eq("id"), eq(99999L));

        // When & Then - should not throw exception (idempotent)
        assertDoesNotThrow(() -> ((com.fulfilment.application.monolith.products.domain.ports.ProductStore) adapter).delete(product));
    }

    @Test
    void testGetAllProductsEmpty() {
        // Given
        doReturn(List.of()).when(adapter).listAll(any(Sort.class));

        // When
        List<Product> products = adapter.getAllProducts();

        // Then
        assertNotNull(products);
        assertTrue(products.isEmpty());
    }
}
