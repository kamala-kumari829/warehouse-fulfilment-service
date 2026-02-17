package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;


public class LocationRepository implements LocationResolver {

    @Override
    public Location resolveByIdentifier(String identifier) {

        if (identifier.equals("DELHI")) {
            return new Location("DELHI", 3, 1000);
        }

        if (identifier.equals("MUMBAI")) {
            return new Location("MUMBAI", 5, 1500);
        }

        return null;
    }
}

