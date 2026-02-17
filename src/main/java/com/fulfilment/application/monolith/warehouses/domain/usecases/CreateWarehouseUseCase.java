package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.exceptions.WarehouseException;
import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class CreateWarehouseUseCase {

  @Inject
  WarehouseStore warehouseStore;

  @Inject
  LocationResolver locationResolver;

  public void create(Warehouse warehouse) {
    if (warehouseStore.findByBusinessUnitCode(warehouse.businessUnitCode) != null) {
      throw new WarehouseException("Business unit code already exists");
    }

    // Validate capacity and stock are not negative
    if (warehouse.capacity < 0) {
      throw new WarehouseException("Warehouse capacity cannot be negative");
    }
    
    if (warehouse.stock != null && warehouse.stock < 0) {
      throw new WarehouseException("Warehouse stock cannot be negative");
    }

    // Validate location
    Location location = locationResolver.resolveByIdentifier(warehouse.location);
    if (location == null) {
      throw new WarehouseException("Invalid location");
    }

    // Check max warehouses at location
    List<Warehouse> allAtLocation = warehouseStore.getAll().stream()
            .filter(w -> w.location.equals(warehouse.location) && !w.isArchived())
            .toList();

    if (allAtLocation.size() >= location.maxNumberOfWarehouses) {
      throw new WarehouseException("Max warehouses reached for location");
    }

    // Validate capacity - total capacity at location cannot exceed location's max capacity
    int totalCapacityAtLocation = allAtLocation.stream().mapToInt(w -> w.capacity).sum();
    if (warehouse.capacity + totalCapacityAtLocation > location.maxCapacity) {
      throw new WarehouseException("Warehouse capacity exceeds location max capacity");
    }

    // Validate capacity can handle stock
    if (warehouse.stock != null && warehouse.capacity < warehouse.stock) {
      throw new WarehouseException("Warehouse capacity cannot hold its own stock");
    }

    warehouse.createdAt = LocalDateTime.now();
    warehouseStore.create(warehouse);
  }
}
