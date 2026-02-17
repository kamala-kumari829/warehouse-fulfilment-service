package com.fulfilment.application.monolith.stores;

import com.fulfilment.application.monolith.stores.domain.models.Store;

public class StoreEvent {
    public enum Type { CREATED, UPDATED }

    public Store store;
    public Type type;

    public StoreEvent(Store store, Type type) {
        this.store = store;
        this.type = type;
    }
}
