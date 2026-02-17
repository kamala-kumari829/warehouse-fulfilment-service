package com.fulfilment.application.monolith.products.adapters.database;

import com.fulfilment.application.monolith.products.domain.models.Product;
import jakarta.persistence.Cacheable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/**
 * JPA Entity for product persistence
 */
@Entity
@Table(name = "product")
@Cacheable
public class ProductEntity {

  @Id
  @GeneratedValue
  public Long id;

  @Column(length = 40, unique = true)
  public String name;

  @Column(nullable = true)
  public String description;

  @Column(precision = 10, scale = 2, nullable = true)
  public BigDecimal price;

  public Integer stock;

  public ProductEntity() {}

  public ProductEntity(Product product) {
    this.id = product.id;
    this.name = product.name;
    this.description = product.description;
    this.price = product.price;
    this.stock = product.stock;
  }

  public Product toDomain() {
    return new Product(id, name, description, price, stock);
  }

  public void updateFrom(Product product) {
    this.name = product.name;
    this.description = product.description;
    this.price = product.price;
    this.stock = product.stock;
  }
}
