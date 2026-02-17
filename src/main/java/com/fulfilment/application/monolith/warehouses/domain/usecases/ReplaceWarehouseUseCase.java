package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.exceptions.WarehouseException;
import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.LocalDateTime;

@ApplicationScoped
public class ReplaceWarehouseUseCase {

  @Inject
  WarehouseStore warehouseStore;

  @Inject
  LocationResolver locationResolver;

  public void replace(String buCode, Warehouse newWarehouse) {
    Warehouse oldWarehouse = warehouseStore.findByBusinessUnitCode(buCode);
    if (oldWarehouse == null || oldWarehouse.isArchived()) {
      throw new WarehouseException("No active warehouse found to replace");
    }

    // Validate capacity and stock are not negative
    if (newWarehouse.capacity < 0) {
      throw new WarehouseException("Warehouse capacity cannot be negative");
    }
    
    if (newWarehouse.stock != null && newWarehouse.stock < 0) {
      throw new WarehouseException("Warehouse stock cannot be negative");
    }

    // Validate location
    Location location = locationResolver.resolveByIdentifier(newWarehouse.location);
    if (location == null) {
      throw new WarehouseException("Invalid location");
    }

    // Capacity must accommodate old warehouse stock
    if (newWarehouse.capacity < oldWarehouse.stock) {
      throw new WarehouseException("New warehouse capacity cannot hold old stock");
    }

    // Stock must match
    if (!newWarehouse.stock.equals(oldWarehouse.stock)) {
      throw new WarehouseException("Stock mismatch with old warehouse");
    }

    // Archive old
    oldWarehouse.archivedAt = LocalDateTime.now();
    warehouseStore.update(oldWarehouse);

    newWarehouse.createdAt = LocalDateTime.now();
    warehouseStore.create(newWarehouse);
  }
}
