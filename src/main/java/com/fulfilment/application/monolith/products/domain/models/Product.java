package com.fulfilment.application.monolith.products.domain.models;

import java.math.BigDecimal;

/**
 * Domain entity - Framework-agnostic product model
 */
public class Product {

  public Long id;
  public String name;
  public String description;
  public BigDecimal price;
  public Integer stock;

  public Product() {}

  public Product(Long id, String name, String description, BigDecimal price, Integer stock) {
    this.id = id;
    this.name = name;
    this.description = description;
    this.price = price;
    this.stock = stock;
  }

  public Product(String name) {
    this.name = name;
  }
}
