package com.fulfilment.application.monolith.stores.domain.models;

/**
 * Domain entity - Framework-agnostic store model
 */
public class Store {

  public Long id;
  public String name;
  public Integer quantityProductsInStock;

  public Store() {}

  public Store(Long id, String name, Integer quantityProductsInStock) {
    this.id = id;
    this.name = name;
    this.quantityProductsInStock = quantityProductsInStock;
  }

  public Store(String name) {
    this.name = name;
  }
}
