package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fulfilment.application.monolith.products.domain.models.Product;
import com.fulfilment.application.monolith.products.domain.ports.ProductStore;
import com.fulfilment.application.monolith.stores.domain.models.Store;
import com.fulfilment.application.monolith.stores.domain.ports.StoreRepository;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import com.fulfilment.application.monolith.warehouses.domain.usecases.WarehouseProductAssignmentUseCase;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WarehouseAssignmentResourceUnitTest {

    @Mock
    private WarehouseRepository warehouseRepository;

    @Mock
    private ProductStore productStore;

    @Mock
    private StoreRepository storeRepository;

    @Mock
    private WarehouseProductAssignmentUseCase assignmentUseCase;

    @InjectMocks
    private WarehouseAssignmentResource resource;

    private DbWarehouse testWarehouse;
    private Product testProduct;
    private Store testStore;
    private WarehouseAssignmentResource.AssignmentRequest testRequest;

    @BeforeEach
    void setUp() {
        testWarehouse = new DbWarehouse();
        testWarehouse.id = 1L;
        testWarehouse.businessUnitCode = "WH001";
        testWarehouse.archivedAt = null;

        testProduct = new Product();
        testProduct.id = 100L;
        testProduct.name = "Test Product";

        testStore = new Store();
        testStore.id = 200L;
        testStore.name = "Test Store";

        testRequest = new WarehouseAssignmentResource.AssignmentRequest();
        testRequest.warehouseBuCode = "WH001";
        testRequest.productId = 100L;
        testRequest.storeId = 200L;
    }

    @Test
    void testCreateAssignmentSuccess() {
        // Given
        when(warehouseRepository.findDbWarehouseByBusinessUnitCode("WH001")).thenReturn(testWarehouse);
        when(productStore.getById(100L)).thenReturn(testProduct);
        when(storeRepository.getById(200L)).thenReturn(testStore);
        doNothing().when(assignmentUseCase).assignWarehouseToProductInStore(any(), any(), any());

        // When
        Response response = resource.createAssignment(testRequest);

        // Then
        assertEquals(201, response.getStatus());
        verify(assignmentUseCase).assignWarehouseToProductInStore(testWarehouse, testProduct, testStore);
    }

    @Test
    void testCreateAssignmentWarehouseNotFound() {
        // Given
        when(warehouseRepository.findDbWarehouseByBusinessUnitCode("WH999")).thenReturn(null);
        testRequest.warehouseBuCode = "WH999";

        // When
        Response response = resource.createAssignment(testRequest);

        // Then
        assertEquals(400, response.getStatus());
        assertEquals("Warehouse not found", response.getEntity());
        verify(assignmentUseCase, never()).assignWarehouseToProductInStore(any(), any(), any());
    }

    @Test
    void testCreateAssignmentWarehouseArchived() {
        // Given
        testWarehouse.archivedAt = LocalDateTime.now();
        when(warehouseRepository.findDbWarehouseByBusinessUnitCode("WH001")).thenReturn(testWarehouse);

        // When
        Response response = resource.createAssignment(testRequest);

        // Then
        assertEquals(400, response.getStatus());
        assertEquals("Warehouse is archived", response.getEntity());
        verify(assignmentUseCase, never()).assignWarehouseToProductInStore(any(), any(), any());
    }

    @Test
    void testCreateAssignmentProductNotFound() {
        // Given
        when(warehouseRepository.findDbWarehouseByBusinessUnitCode("WH001")).thenReturn(testWarehouse);
        when(productStore.getById(100L)).thenReturn(null);

        // When
        Response response = resource.createAssignment(testRequest);

        // Then
        assertEquals(400, response.getStatus());
        assertEquals("Product not found", response.getEntity());
        verify(assignmentUseCase, never()).assignWarehouseToProductInStore(any(), any(), any());
    }

    @Test
    void testCreateAssignmentStoreNotFound() {
        // Given
        when(warehouseRepository.findDbWarehouseByBusinessUnitCode("WH001")).thenReturn(testWarehouse);
        when(productStore.getById(100L)).thenReturn(testProduct);
        when(storeRepository.getById(200L)).thenReturn(null);

        // When
        Response response = resource.createAssignment(testRequest);

        // Then
        assertEquals(400, response.getStatus());
        assertEquals("Store not found", response.getEntity());
        verify(assignmentUseCase, never()).assignWarehouseToProductInStore(any(), any(), any());
    }

    @Test
    void testCreateAssignmentUseCaseThrowsException() {
        // Given
        when(warehouseRepository.findDbWarehouseByBusinessUnitCode("WH001")).thenReturn(testWarehouse);
        when(productStore.getById(100L)).thenReturn(testProduct);
        when(storeRepository.getById(200L)).thenReturn(testStore);
        doThrow(new RuntimeException("Duplicate assignment")).when(assignmentUseCase)
            .assignWarehouseToProductInStore(any(), any(), any());

        // When
        Response response = resource.createAssignment(testRequest);

        // Then
        assertEquals(400, response.getStatus());
        assertEquals("Duplicate assignment", response.getEntity());
    }

    // Note: testGetAllAssignments methods removed because they require static mocking
    // which needs mockito-inline dependency. The getAllAssignments() method is tested
    // in WarehouseAssignmentResourceTest (integration test)

    // Tests for AssignmentRequest inner class
    @Test
    void testAssignmentRequestDefaultConstructor() {
        // When
        WarehouseAssignmentResource.AssignmentRequest request = new WarehouseAssignmentResource.AssignmentRequest();

        // Then
        assertNotNull(request);
        assertNull(request.warehouseBuCode);
        assertNull(request.productId);
        assertNull(request.storeId);
    }

    @Test
    void testAssignmentRequestSetWarehouseBuCode() {
        // Given
        WarehouseAssignmentResource.AssignmentRequest request = new WarehouseAssignmentResource.AssignmentRequest();

        // When
        request.warehouseBuCode = "WH001";

        // Then
        assertEquals("WH001", request.warehouseBuCode);
    }

    @Test
    void testAssignmentRequestSetProductId() {
        // Given
        WarehouseAssignmentResource.AssignmentRequest request = new WarehouseAssignmentResource.AssignmentRequest();

        // When
        request.productId = 100L;

        // Then
        assertEquals(100L, request.productId);
    }

    @Test
    void testAssignmentRequestSetStoreId() {
        // Given
        WarehouseAssignmentResource.AssignmentRequest request = new WarehouseAssignmentResource.AssignmentRequest();

        // When
        request.storeId = 200L;

        // Then
        assertEquals(200L, request.storeId);
    }

    @Test
    void testAssignmentRequestSetAllFields() {
        // Given
        WarehouseAssignmentResource.AssignmentRequest request = new WarehouseAssignmentResource.AssignmentRequest();

        // When
        request.warehouseBuCode = "WH999";
        request.productId = 999L;
        request.storeId = 888L;

        // Then
        assertEquals("WH999", request.warehouseBuCode);
        assertEquals(999L, request.productId);
        assertEquals(888L, request.storeId);
    }
}
