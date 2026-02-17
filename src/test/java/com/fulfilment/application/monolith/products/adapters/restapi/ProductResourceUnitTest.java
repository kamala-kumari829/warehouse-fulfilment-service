package com.fulfilment.application.monolith.products.adapters.restapi;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fulfilment.application.monolith.products.domain.models.Product;
import com.fulfilment.application.monolith.products.domain.ports.ProductStore;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductResourceUnitTest {

    @Mock
    private ProductStore productStore;

    @InjectMocks
    private ProductResource resource;

    private Product testProduct;

    @BeforeEach
    void setUp() {
        testProduct = new Product();
        testProduct.id = 1L;
        testProduct.name = "Test Product";
        testProduct.description = "Test Description";
        testProduct.price = new BigDecimal("99.99");
        testProduct.stock = 100;
    }

    @Test
    void testGet() {
        // Given
        Product product1 = new Product();
        product1.id = 1L;
        product1.name = "Product 1";

        Product product2 = new Product();
        product2.id = 2L;
        product2.name = "Product 2";

        when(productStore.getAllProducts()).thenReturn(Arrays.asList(product1, product2));

        // When
        List<Product> products = resource.get();

        // Then
        assertEquals(2, products.size());
        verify(productStore).getAllProducts();
    }

    @Test
    void testGetSingleExists() {
        // Given
        when(productStore.getById(1L)).thenReturn(testProduct);

        // When
        Product result = resource.getSingle(1L);

        // Then
        assertNotNull(result);
        assertEquals("Test Product", result.name);
        verify(productStore).getById(1L);
    }

    @Test
    void testGetSingleNotFound() {
        // Given
        when(productStore.getById(999L)).thenReturn(null);

        // When & Then
        WebApplicationException exception = assertThrows(
            WebApplicationException.class,
            () -> resource.getSingle(999L)
        );
        assertEquals(404, exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("does not exist"));
    }

    @Test
    void testCreateValid() {
        // Given
        Product newProduct = new Product();
        newProduct.name = "New Product";
        newProduct.description = "New Description";
        newProduct.price = new BigDecimal("50.00");
        newProduct.stock = 50;

        doNothing().when(productStore).persist(any(Product.class));

        // When
        Response response = resource.create(newProduct);

        // Then
        assertEquals(201, response.getStatus());
        verify(productStore).persist(newProduct);
    }

    @Test
    void testCreateWithId() {
        // Given
        Product newProduct = new Product();
        newProduct.id = 100L; // Should not be set
        newProduct.name = "Invalid Product";

        // When & Then
        WebApplicationException exception = assertThrows(
            WebApplicationException.class,
            () -> resource.create(newProduct)
        );
        assertEquals(422, exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("Id was invalidly set"));
        verify(productStore, never()).persist(any());
    }

    @Test
    void testUpdateValid() {
        // Given
        Product updates = new Product();
        updates.name = "Updated Name";
        updates.description = "Updated Description";
        updates.price = new BigDecimal("120.00");
        updates.stock = 200;

        when(productStore.getById(1L)).thenReturn(testProduct);
        doNothing().when(productStore).update(any(Product.class));

        // When
        Product result = resource.update(1L, updates);

        // Then
        assertEquals("Updated Name", result.name);
        assertEquals("Updated Description", result.description);
        assertEquals(0, new BigDecimal("120.00").compareTo(result.price));
        assertEquals(200, result.stock);
        verify(productStore).update(testProduct);
    }

    @Test
    void testUpdateNullName() {
        // Given
        Product updates = new Product();
        updates.name = null;
        updates.description = "Some description";

        // When & Then
        WebApplicationException exception = assertThrows(
            WebApplicationException.class,
            () -> resource.update(1L, updates)
        );
        assertEquals(422, exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("Name was not set"));
        verify(productStore, never()).update(any());
    }

    @Test
    void testUpdateNotFound() {
        // Given
        Product updates = new Product();
        updates.name = "Updated Name";

        when(productStore.getById(999L)).thenReturn(null);

        // When & Then
        WebApplicationException exception = assertThrows(
            WebApplicationException.class,
            () -> resource.update(999L, updates)
        );
        assertEquals(404, exception.getResponse().getStatus());
        verify(productStore, never()).update(any());
    }

    @Test
    void testDeleteExists() {
        // Given
        when(productStore.getById(1L)).thenReturn(testProduct);
        doNothing().when(productStore).delete(any(Product.class));

        // When
        Response response = resource.delete(1L);

        // Then
        assertEquals(204, response.getStatus());
        verify(productStore).delete(testProduct);
    }

    @Test
    void testDeleteNotFound() {
        // Given
        when(productStore.getById(999L)).thenReturn(null);

        // When & Then
        WebApplicationException exception = assertThrows(
            WebApplicationException.class,
            () -> resource.delete(999L)
        );
        assertEquals(404, exception.getResponse().getStatus());
        verify(productStore, never()).delete(any());
    }

    @Test
    void testGetEmpty() {
        // Given
        when(productStore.getAllProducts()).thenReturn(List.of());

        // When
        List<Product> products = resource.get();

        // Then
        assertTrue(products.isEmpty());
        verify(productStore).getAllProducts();
    }

    // ErrorMapper tests
    @Test
    void testErrorMapperWithWebApplicationException() {
        // Given
        ProductResource.ErrorMapper errorMapper = new ProductResource.ErrorMapper();
        errorMapper.objectMapper = new ObjectMapper();
        WebApplicationException exception = new WebApplicationException("Test error", 404);

        // When
        Response response = errorMapper.toResponse(exception);

        // Then
        assertEquals(404, response.getStatus());
        ObjectNode entity = (ObjectNode) response.getEntity();
        assertEquals("jakarta.ws.rs.WebApplicationException", entity.get("exceptionType").asText());
        assertEquals(404, entity.get("code").asInt());
        assertEquals("Test error", entity.get("error").asText());
    }

    @Test
    void testErrorMapperWithGenericException() {
        // Given
        ProductResource.ErrorMapper errorMapper = new ProductResource.ErrorMapper();
        errorMapper.objectMapper = new ObjectMapper();
        RuntimeException exception = new RuntimeException("Generic error");

        // When
        Response response = errorMapper.toResponse(exception);

        // Then
        assertEquals(500, response.getStatus());
        ObjectNode entity = (ObjectNode) response.getEntity();
        assertEquals("java.lang.RuntimeException", entity.get("exceptionType").asText());
        assertEquals(500, entity.get("code").asInt());
        assertEquals("Generic error", entity.get("error").asText());
    }

    @Test
    void testErrorMapperWithNullMessage() {
        // Given
        ProductResource.ErrorMapper errorMapper = new ProductResource.ErrorMapper();
        errorMapper.objectMapper = new ObjectMapper();
        RuntimeException exception = new RuntimeException((String) null);

        // When
        Response response = errorMapper.toResponse(exception);

        // Then
        assertEquals(500, response.getStatus());
        ObjectNode entity = (ObjectNode) response.getEntity();
        assertEquals("java.lang.RuntimeException", entity.get("exceptionType").asText());
        assertEquals(500, entity.get("code").asInt());
        assertNull(entity.get("error"));
    }
}
