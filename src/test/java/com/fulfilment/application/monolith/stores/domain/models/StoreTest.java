package com.fulfilment.application.monolith.stores.domain.models;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StoreTest {

    private Store store;

    @BeforeEach
    void setUp() {
        store = new Store();
    }

    @Test
    void testDefaultConstructor() {
        assertNull(store.id);
        assertNull(store.name);
        assertNull(store.quantityProductsInStock);
    }

    @Test
    void testConstructorWithName() {
        Store s = new Store("Store Name");
        assertNull(s.id);
        assertEquals("Store Name", s.name);
        assertNull(s.quantityProductsInStock);
    }

    @Test
    void testFullConstructor() {
        Store s = new Store(1L, "Store XYZ", 500);
        
        assertEquals(1L, s.id);
        assertEquals("Store XYZ", s.name);
        assertEquals(500, s.quantityProductsInStock);
    }

    @Test
    void testSetId() {
        store.id = 123L;
        assertEquals(123L, store.id);
    }

    @Test
    void testSetName() {
        store.name = "Main Store";
        assertEquals("Main Store", store.name);
    }

    @Test
    void testSetQuantityProductsInStock() {
        store.quantityProductsInStock = 1000;
        assertEquals(1000, store.quantityProductsInStock);
    }

    @Test
    void testAllFieldsTogether() {
        store.id = 999L;
        store.name = "Downtown Store";
        store.quantityProductsInStock = 2500;

        assertEquals(999L, store.id);
        assertEquals("Downtown Store", store.name);
        assertEquals(2500, store.quantityProductsInStock);
    }

    @Test
    void testQuantityWithZeroValue() {
        store.quantityProductsInStock = 0;
        assertEquals(0, store.quantityProductsInStock);
    }

    @Test
    void testNegativeQuantity() {
        store.quantityProductsInStock = -10;
        assertEquals(-10, store.quantityProductsInStock);
    }

    @Test
    void testMultipleStoreInstances() {
        Store s1 = new Store(1L, "Store1", 100);
        Store s2 = new Store(2L, "Store2", 200);

        assertNotSame(s1, s2);
        assertNotEquals(s1.id, s2.id);
        assertNotEquals(s1.name, s2.name);
        assertNotEquals(s1.quantityProductsInStock, s2.quantityProductsInStock);
    }

    @Test
    void testReplaceAllFields() {
        store.id = 1L;
        store.name = "Original Store";
        store.quantityProductsInStock = 100;

        store.id = 2L;
        store.name = "Updated Store";
        store.quantityProductsInStock = 500;

        assertEquals(2L, store.id);
        assertEquals("Updated Store", store.name);
        assertEquals(500, store.quantityProductsInStock);
    }

    @Test
    void testStoreWithLongName() {
        String longName = "Very Long Store Name With Many Characters To Test Field Length";
        store.name = longName;
        assertEquals(longName, store.name);
    }

    @Test
    void testStoreWithLargeQuantity() {
        store.quantityProductsInStock = Integer.MAX_VALUE;
        assertEquals(Integer.MAX_VALUE, store.quantityProductsInStock);
    }
}
