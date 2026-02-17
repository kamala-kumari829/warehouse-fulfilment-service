package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import com.fulfilment.application.monolith.warehouses.domain.models.WarehouseProductAssignment;
import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseProductAssignmentRepository;
import com.fulfilment.application.monolith.products.domain.models.Product;
import com.fulfilment.application.monolith.products.adapters.database.ProductEntity;
import com.fulfilment.application.monolith.products.adapters.database.ProductRepositoryAdapter;
import com.fulfilment.application.monolith.stores.domain.models.Store;
import com.fulfilment.application.monolith.stores.adapters.database.StoreEntity;
import com.fulfilment.application.monolith.stores.adapters.database.StoreRepositoryAdapter;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
public class WarehouseProductAssignmentUseCase {

    @Inject
    WarehouseProductAssignmentRepository repository;

    @Inject
    ProductRepositoryAdapter productRepository;

    @Inject
    StoreRepositoryAdapter storeRepository;

    @Transactional
    public void assignWarehouseToProductInStore(DbWarehouse warehouse, Product product, Store store) {

        // Convert domain models to entities for JPA persistence
        ProductEntity productEntity = productRepository.findById(product.id);
        StoreEntity storeEntity = storeRepository.findById(store.id);

        // Check for duplicate assignment
        List<WarehouseProductAssignment> existingAssignments = 
                repository.findByStoreAndProduct(store.id, product.id);
        boolean duplicateExists = existingAssignments.stream()
                .anyMatch(a -> a.warehouse.id.equals(warehouse.id));
        if (duplicateExists) {
            throw new RuntimeException("Assignment already exists");
        }

        // Constraint 1: Product can be fulfilled by max 2 warehouses per store
        List<WarehouseProductAssignment> assignmentsForProduct =
                repository.findByStoreAndProduct(store.id, product.id);
        if (assignmentsForProduct.size() >= 2) {
            throw new RuntimeException("Product can be fulfilled by maximum 2 warehouses per store");
        }

        // Constraint 2: Store can be fulfilled by max 3 warehouses
        List<WarehouseProductAssignment> assignmentsForStore = repository.findByStore(store.id);
        long uniqueWarehouses = assignmentsForStore.stream().map(a -> a.warehouse.id).distinct().count();
        if (!assignmentsForStore.stream().anyMatch(a -> a.warehouse.id.equals(warehouse.id)) &&
                uniqueWarehouses >= 3) {
            throw new RuntimeException("Store can be fulfilled by maximum 3 warehouses");
        }

        // Constraint 3: Warehouse can store max 5 types of products
        List<WarehouseProductAssignment> assignmentsForWarehouse = repository.findByWarehouse(warehouse.id);
        long uniqueProducts = assignmentsForWarehouse.stream().map(a -> a.product.id).distinct().count();
        if (!assignmentsForWarehouse.stream().anyMatch(a -> a.product.id.equals(product.id)) &&
                uniqueProducts >= 5) {
            throw new RuntimeException("Warehouse can store maximum 5 types of products");
        }

        // Create assignment
        WarehouseProductAssignment assignment = new WarehouseProductAssignment(warehouse, productEntity, storeEntity);
        repository.persist(assignment);
    }

}
