package com.fulfilment.application.monolith.stores.domain.ports;

import com.fulfilment.application.monolith.stores.domain.models.Store;
import java.util.List;

/**
 * Port interface for store persistence operations
 */
public interface StoreRepository {

  List<Store> getAllStores();

  Store getById(Long id);

  void persist(Store store);

  void update(Store store);

  void delete(Store store);
}
