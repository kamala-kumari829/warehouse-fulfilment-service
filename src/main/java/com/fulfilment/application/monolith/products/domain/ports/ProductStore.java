package com.fulfilment.application.monolith.products.domain.ports;

import com.fulfilment.application.monolith.products.domain.models.Product;
import java.util.List;

/**
 * Port interface for product persistence operations
 */
public interface ProductStore {

  List<Product> getAllProducts();

  Product getById(Long id);

  void persist(Product product);

  void update(Product product);

  void delete(Product product);
}
