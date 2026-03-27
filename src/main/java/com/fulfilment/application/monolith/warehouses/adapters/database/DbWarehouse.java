package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "warehouse")
@Cacheable
public class DbWarehouse {

  @Id @GeneratedValue public Long id;
  public String businessUnitCode;
  public String location;
  public Integer capacity;
  public Integer stock;
  public LocalDateTime createdAt;
  public LocalDateTime archivedAt;

  public DbWarehouse() {}

  public DbWarehouse(Warehouse warehouse) {
    this.businessUnitCode = warehouse.businessUnitCode;
    this.location = warehouse.location;
    this.capacity = warehouse.capacity;
    this.stock = warehouse.stock;
    this.createdAt = warehouse.createdAt;
    this.archivedAt = warehouse.archivedAt;
  }

  public Warehouse toWarehouse() {
    Warehouse w = new Warehouse();
    w.id = this.id;
    w.businessUnitCode = this.businessUnitCode;
    w.location = this.location;
    w.capacity = this.capacity;
    w.stock = this.stock;
    w.createdAt = this.createdAt;
    w.archivedAt = this.archivedAt;
    return w;
  }

  public void updateFrom(Warehouse warehouse) {
    this.capacity = warehouse.capacity;
    this.stock = warehouse.stock;
    this.archivedAt = warehouse.archivedAt;
  }
}
