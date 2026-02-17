package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fulfilment.application.monolith.products.domain.models.Product;
import com.fulfilment.application.monolith.stores.domain.models.Store;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;

public class WarehouseProductAssignmentRequest {
    public Store store;
    public Product product;
    public DbWarehouse warehouse;
}