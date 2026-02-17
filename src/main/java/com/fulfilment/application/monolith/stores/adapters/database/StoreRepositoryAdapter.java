package com.fulfilment.application.monolith.stores.adapters.database;

import com.fulfilment.application.monolith.stores.domain.models.Store;
import com.fulfilment.application.monolith.stores.domain.ports.StoreRepository;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

/**
 * Database adapter implementing StoreRepository port
 */
@ApplicationScoped
public class StoreRepositoryAdapter implements StoreRepository, PanacheRepository<StoreEntity> {

  @Override
  public List<Store> getAllStores() {
    return listAll(Sort.by("name")).stream()
        .map(StoreEntity::toDomain)
        .toList();
  }

  @Override
  public Store getById(Long id) {
    StoreEntity entity = find("id", id).firstResult();
    return entity != null ? entity.toDomain() : null;
  }

  @Override
  public void persist(Store store) {
    if (store == null) {
      throw new IllegalArgumentException("Store cannot be null");
    }
    StoreEntity entity = new StoreEntity(store);
    persist(entity);
    store.id = entity.id; // Pragmatic: populate ID for current design
  }

  @Override
  public void update(Store store) {
    if (store == null || store.id == null) {
      throw new IllegalArgumentException("Store and store ID cannot be null");
    }
    StoreEntity entity = find("id", store.id).firstResult();
    if (entity != null) {
      entity.updateFrom(store);
    } else {
      throw new IllegalArgumentException("Store not found with id: " + store.id);
    }
  }

  @Override
  public void delete(Store store) {
    if (store == null || store.id == null) {
      throw new IllegalArgumentException("Store and store ID cannot be null");
    }
    StoreEntity entity = find("id", store.id).firstResult();
    if (entity != null) {
      delete(entity);
    }
    // Silently ignore if not found - idempotent delete
  }
}
