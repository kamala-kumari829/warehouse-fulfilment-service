package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LocationRepositoryUnitTest {

    private LocationRepository repository;

    @BeforeEach
    void setUp() {
        repository = new LocationRepository();
    }

    @Test
    void testResolveByIdentifierDelhi() {
        // When
        Location location = repository.resolveByIdentifier("DELHI");

        // Then
        assertNotNull(location);
        assertEquals("DELHI", location.identification);
        assertEquals(3, location.maxNumberOfWarehouses);
        assertEquals(1000, location.maxCapacity);
    }

    @Test
    void testResolveByIdentifierMumbai() {
        // When
        Location location = repository.resolveByIdentifier("MUMBAI");

        // Then
        assertNotNull(location);
        assertEquals("MUMBAI", location.identification);
        assertEquals(5, location.maxNumberOfWarehouses);
        assertEquals(1500, location.maxCapacity);
    }

    @Test
    void testResolveByIdentifierUnknown() {
        // When
        Location location = repository.resolveByIdentifier("BANGALORE");

        // Then
        assertNull(location);
    }

    @Test
    void testResolveByIdentifierEmpty() {
        // When
        Location location = repository.resolveByIdentifier("");

        // Then
        assertNull(location);
    }

    @Test
    void testResolveByIdentifierCaseSensitive() {
        // When
        Location location1 = repository.resolveByIdentifier("delhi");
        Location location2 = repository.resolveByIdentifier("Delhi");

        // Then
        assertNull(location1);
        assertNull(location2);
    }

    @Test
    void testMultipleResolves() {
        // When
        Location delhi1 = repository.resolveByIdentifier("DELHI");
        Location mumbai = repository.resolveByIdentifier("MUMBAI");
        Location delhi2 = repository.resolveByIdentifier("DELHI");

        // Then
        assertNotNull(delhi1);
        assertNotNull(mumbai);
        assertNotNull(delhi2);
        assertEquals("DELHI", delhi1.identification);
        assertEquals("MUMBAI", mumbai.identification);
        assertEquals("DELHI", delhi2.identification);
    }
}
