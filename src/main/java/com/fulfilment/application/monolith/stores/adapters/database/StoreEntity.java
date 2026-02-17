package com.fulfilment.application.monolith.stores.adapters.database;

import com.fulfilment.application.monolith.stores.domain.models.Store;
import jakarta.persistence.Cacheable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * JPA Entity for store persistence
 */
@Entity
@Table(name = "store")
@Cacheable
public class StoreEntity {

  @Id
  @GeneratedValue
  public Long id;

  @Column(length = 40, unique = true)
  public String name;

  public Integer quantityProductsInStock;

  public StoreEntity() {}

  public StoreEntity(Store store) {
    this.id = store.id;
    this.name = store.name;
    this.quantityProductsInStock = store.quantityProductsInStock;
  }

  public Store toDomain() {
    return new Store(id, name, quantityProductsInStock);
  }

  public void updateFrom(Store store) {
    this.name = store.name;
    this.quantityProductsInStock = store.quantityProductsInStock;
  }
}
