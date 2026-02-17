package com.fulfilment.application.monolith.products.adapters.database;

import com.fulfilment.application.monolith.products.domain.models.Product;
import com.fulfilment.application.monolith.products.domain.ports.ProductStore;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

/**
 * Database adapter implementing ProductStore port
 */
@ApplicationScoped
public class ProductRepositoryAdapter implements ProductStore, PanacheRepository<ProductEntity> {

  @Override
  public List<Product> getAllProducts() {
    return listAll(Sort.by("name")).stream()
        .map(ProductEntity::toDomain)
        .toList();
  }

  @Override
  public Product getById(Long id) {
    ProductEntity entity = find("id", id).firstResult();
    return entity != null ? entity.toDomain() : null;
  }

  @Override
  public void persist(Product product) {
    if (product == null) {
      throw new IllegalArgumentException("Product cannot be null");
    }
    ProductEntity entity = new ProductEntity(product);
    persist(entity);
    product.id = entity.id; // Pragmatic: populate ID for current design
  }

  @Override
  public void update(Product product) {
    if (product == null || product.id == null) {
      throw new IllegalArgumentException("Product and product ID cannot be null");
    }
    ProductEntity entity = find("id", product.id).firstResult();
    if (entity != null) {
      entity.updateFrom(product);
    } else {
      throw new IllegalArgumentException("Product not found with id: " + product.id);
    }
  }

  @Override
  public void delete(Product product) {
    if (product == null || product.id == null) {
      throw new IllegalArgumentException("Product and product ID cannot be null");
    }
    ProductEntity entity = find("id", product.id).firstResult();
    if (entity != null) {
      delete(entity);
    }
    // Silently ignore if not found - idempotent delete
  }
}
