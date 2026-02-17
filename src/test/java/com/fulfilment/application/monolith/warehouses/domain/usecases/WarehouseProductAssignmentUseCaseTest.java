package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.products.adapters.database.ProductEntity;
import com.fulfilment.application.monolith.products.adapters.database.ProductRepositoryAdapter;
import com.fulfilment.application.monolith.products.domain.models.Product;
import com.fulfilment.application.monolith.stores.adapters.database.StoreEntity;
import com.fulfilment.application.monolith.stores.adapters.database.StoreRepositoryAdapter;
import com.fulfilment.application.monolith.stores.domain.models.Store;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseProductAssignmentRepository;
import com.fulfilment.application.monolith.warehouses.domain.models.WarehouseProductAssignment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WarehouseProductAssignmentUseCaseTest {

    @Mock
    WarehouseProductAssignmentRepository repository;

    @Mock
    ProductRepositoryAdapter productRepository;

    @Mock
    StoreRepositoryAdapter storeRepository;

    @InjectMocks
    WarehouseProductAssignmentUseCase useCase;

    private DbWarehouse warehouse;
    private Product product;
    private Store store;
    private ProductEntity productEntity;
    private StoreEntity storeEntity;

    @BeforeEach
    void setUp() {
        warehouse = new DbWarehouse();
        warehouse.id = 1L;
        warehouse.businessUnitCode = "WH001";

        product = new Product();
        product.id = 10L;
        product.name = "Test Product";

        store = new Store();
        store.id = 100L;
        store.name = "Test Store";

        productEntity = new ProductEntity();
        productEntity.id = 10L;
        productEntity.name = "Test Product";

        storeEntity = new StoreEntity();
        storeEntity.id = 100L;
        storeEntity.name = "Test Store";
    }

    @Test
    void testSuccessfulAssignment() {
        when(productRepository.findById(10L)).thenReturn(productEntity);
        when(storeRepository.findById(100L)).thenReturn(storeEntity);
        when(repository.findByStoreAndProduct(100L, 10L)).thenReturn(new ArrayList<>());
        when(repository.findByStore(100L)).thenReturn(new ArrayList<>());
        when(repository.findByWarehouse(1L)).thenReturn(new ArrayList<>());

        useCase.assignWarehouseToProductInStore(warehouse, product, store);

        verify(repository).persist(any(WarehouseProductAssignment.class));
    }

    @Test
    void testDuplicateAssignmentThrowsException() {
        WarehouseProductAssignment existing = new WarehouseProductAssignment();
        existing.warehouse = warehouse;
        existing.product = productEntity;
        existing.store = storeEntity;

        when(productRepository.findById(10L)).thenReturn(productEntity);
        when(storeRepository.findById(100L)).thenReturn(storeEntity);
        when(repository.findByStoreAndProduct(100L, 10L)).thenReturn(List.of(existing));

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                useCase.assignWarehouseToProductInStore(warehouse, product, store)
        );

        assertEquals("Assignment already exists", exception.getMessage());
        verify(repository, never()).persist(any(WarehouseProductAssignment.class));
    }

    @Test
    void testProductCanHaveMaxTwoWarehousesPerStore() {
        DbWarehouse warehouse2 = new DbWarehouse();
        warehouse2.id = 2L;
        DbWarehouse warehouse3 = new DbWarehouse();
        warehouse3.id = 3L;

        WarehouseProductAssignment assignment1 = new WarehouseProductAssignment();
        assignment1.warehouse = warehouse2;
        assignment1.product = productEntity;
        assignment1.store = storeEntity;

        WarehouseProductAssignment assignment2 = new WarehouseProductAssignment();
        assignment2.warehouse = warehouse3;
        assignment2.product = productEntity;
        assignment2.store = storeEntity;

        when(productRepository.findById(10L)).thenReturn(productEntity);
        when(storeRepository.findById(100L)).thenReturn(storeEntity);
        when(repository.findByStoreAndProduct(100L, 10L)).thenReturn(List.of(assignment1, assignment2));

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                useCase.assignWarehouseToProductInStore(warehouse, product, store)
        );

        assertEquals("Product can be fulfilled by maximum 2 warehouses per store", exception.getMessage());
        verify(repository, never()).persist(any(WarehouseProductAssignment.class));
    }

    @Test
    void testStoreCanHaveMaxThreeWarehouses() {
        DbWarehouse wh2 = new DbWarehouse();
        wh2.id = 2L;
        DbWarehouse wh3 = new DbWarehouse();
        wh3.id = 3L;
        DbWarehouse wh4 = new DbWarehouse();
        wh4.id = 4L;

        Product product2 = new Product(20L, "Product2", "desc", BigDecimal.TEN, 50);
        Product product3 = new Product(30L, "Product3", "desc", BigDecimal.TEN, 50);

        ProductEntity productEntity2 = new ProductEntity();
        productEntity2.id = 20L;
        ProductEntity productEntity3 = new ProductEntity();
        productEntity3.id = 30L;

        WarehouseProductAssignment assignment1 = new WarehouseProductAssignment(wh2, productEntity2, storeEntity);
        WarehouseProductAssignment assignment2 = new WarehouseProductAssignment(wh3, productEntity3, storeEntity);
        WarehouseProductAssignment assignment3 = new WarehouseProductAssignment(wh4, productEntity, storeEntity);

        when(productRepository.findById(10L)).thenReturn(productEntity);
        when(storeRepository.findById(100L)).thenReturn(storeEntity);
        when(repository.findByStoreAndProduct(100L, 10L)).thenReturn(new ArrayList<>());
        when(repository.findByStore(100L)).thenReturn(List.of(assignment1, assignment2, assignment3));

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                useCase.assignWarehouseToProductInStore(warehouse, product, store)
        );

        assertEquals("Store can be fulfilled by maximum 3 warehouses", exception.getMessage());
        verify(repository, never()).persist(any(WarehouseProductAssignment.class));
    }

    @Test
    void testWarehouseCanStoreMaxFiveTypeProducts() {
        Product p2 = new Product(20L, "P2", "desc", BigDecimal.TEN, 50);
        Product p3 = new Product(30L, "P3", "desc", BigDecimal.TEN, 50);
        Product p4 = new Product(40L, "P4", "desc", BigDecimal.TEN, 50);
        Product p5 = new Product(50L, "P5", "desc", BigDecimal.TEN, 50);
        Product p6 = new Product(60L, "P6", "desc", BigDecimal.TEN, 50);

        ProductEntity pe2 = new ProductEntity();
        pe2.id = 20L;
        ProductEntity pe3 = new ProductEntity();
        pe3.id = 30L;
        ProductEntity pe4 = new ProductEntity();
        pe4.id = 40L;
        ProductEntity pe5 = new ProductEntity();
        pe5.id = 50L;
        ProductEntity pe6 = new ProductEntity();
        pe6.id = 60L;

        WarehouseProductAssignment a1 = new WarehouseProductAssignment(warehouse, pe2, storeEntity);
        WarehouseProductAssignment a2 = new WarehouseProductAssignment(warehouse, pe3, storeEntity);
        WarehouseProductAssignment a3 = new WarehouseProductAssignment(warehouse, pe4, storeEntity);
        WarehouseProductAssignment a4 = new WarehouseProductAssignment(warehouse, pe5, storeEntity);
        WarehouseProductAssignment a5 = new WarehouseProductAssignment(warehouse, pe6, storeEntity);

        when(productRepository.findById(10L)).thenReturn(productEntity);
        when(storeRepository.findById(100L)).thenReturn(storeEntity);
        when(repository.findByStoreAndProduct(100L, 10L)).thenReturn(new ArrayList<>());
        when(repository.findByStore(100L)).thenReturn(new ArrayList<>());
        when(repository.findByWarehouse(1L)).thenReturn(List.of(a1, a2, a3, a4, a5));

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                useCase.assignWarehouseToProductInStore(warehouse, product, store)
        );

        assertEquals("Warehouse can store maximum 5 types of products", exception.getMessage());
        verify(repository, never()).persist(any(WarehouseProductAssignment.class));
    }

    @Test
    void testAssignmentAllowedWhenWarehouseAlreadyHasProduct() {
        // Warehouse has the same product for a different store - should be allowed
        StoreEntity anotherStore = new StoreEntity();
        anotherStore.id = 200L;

        WarehouseProductAssignment existingAssignment = new WarehouseProductAssignment(warehouse, productEntity, anotherStore);

        when(productRepository.findById(10L)).thenReturn(productEntity);
        when(storeRepository.findById(100L)).thenReturn(storeEntity);
        when(repository.findByStoreAndProduct(100L, 10L)).thenReturn(new ArrayList<>());
        when(repository.findByStore(100L)).thenReturn(new ArrayList<>());
        when(repository.findByWarehouse(1L)).thenReturn(List.of(existingAssignment));

        useCase.assignWarehouseToProductInStore(warehouse, product, store);

        verify(repository).persist(any(WarehouseProductAssignment.class));
    }

    @Test
    void testAssignmentAllowedWhenStoreAlreadyUsesWarehouse() {
        // Store already uses this warehouse for another product - should be allowed
        ProductEntity anotherProduct = new ProductEntity();
        anotherProduct.id = 999L;

        WarehouseProductAssignment existingAssignment = new WarehouseProductAssignment(warehouse, anotherProduct, storeEntity);

        when(productRepository.findById(10L)).thenReturn(productEntity);
        when(storeRepository.findById(100L)).thenReturn(storeEntity);
        when(repository.findByStoreAndProduct(100L, 10L)).thenReturn(new ArrayList<>());
        when(repository.findByStore(100L)).thenReturn(List.of(existingAssignment));
        when(repository.findByWarehouse(1L)).thenReturn(new ArrayList<>());

        useCase.assignWarehouseToProductInStore(warehouse, product, store);

        verify(repository).persist(any(WarehouseProductAssignment.class));
    }
}
