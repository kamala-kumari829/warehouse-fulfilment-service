package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.WarehouseProductAssignment;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class WarehouseProductAssignmentRepository implements PanacheRepository<WarehouseProductAssignment> {

    public List<WarehouseProductAssignment> findByStoreAndProduct(Long storeId, Long productId) {
        return list("store.id = ?1 and product.id = ?2", storeId, productId);
    }

    public List<WarehouseProductAssignment> findByStore(Long storeId) {
        return list("store.id = ?1", storeId);
    }

    public List<WarehouseProductAssignment> findByWarehouse(Long warehouseId) {
        return list("warehouse.id = ?1", warehouseId);
    }

    public List<WarehouseProductAssignment> findByWarehouseAndStore(Long warehouseId, Long storeId) {
        return list("warehouse.id = ?1 and store.id = ?2", warehouseId, storeId);
    }

}
