package com.fulfilment.application.monolith.warehouses.domain.models;

import com.fulfilment.application.monolith.products.adapters.database.ProductEntity;
import com.fulfilment.application.monolith.stores.adapters.database.StoreEntity;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;

@Entity
@Table(name = "warehouse_product_assignment",
        uniqueConstraints = @UniqueConstraint(columnNames = {"store_id", "product_id", "warehouse_id"}))
public class WarehouseProductAssignment extends PanacheEntityBase {

    @Id
    @GeneratedValue
    public Long id;

    @ManyToOne
    @JoinColumn(name = "warehouse_id", nullable = false)
    public DbWarehouse warehouse;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    public ProductEntity product;

    @ManyToOne
    @JoinColumn(name = "store_id", nullable = false)
    public StoreEntity store;

    public WarehouseProductAssignment() {}

    public WarehouseProductAssignment(DbWarehouse warehouse, ProductEntity product, StoreEntity store) {
        this.warehouse = warehouse;
        this.product = product;
        this.store = store;
    }
}
