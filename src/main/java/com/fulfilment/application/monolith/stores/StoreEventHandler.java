package com.fulfilment.application.monolith.stores;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.TransactionPhase;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

@ApplicationScoped
public class StoreEventHandler {

    @Inject
    LegacyStoreManagerGateway legacyStoreManagerGateway;

    private static final Logger LOGGER = Logger.getLogger(StoreEventHandler.class.getName());

    public void onStoreCreated(@Observes(during = TransactionPhase.AFTER_SUCCESS) StoreEvent event) {
        if (event.type == StoreEvent.Type.CREATED) {
            LOGGER.info("Store created event received after transaction commit: " + event.store.name);
            legacyStoreManagerGateway.createStoreOnLegacySystem(event.store);
        } else if (event.type == StoreEvent.Type.UPDATED) {
            LOGGER.info("Store updated event received after transaction commit: " + event.store.name);
            legacyStoreManagerGateway.updateStoreOnLegacySystem(event.store);
        }
    }
}