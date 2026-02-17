package com.fulfilment.application.monolith.products.domain.models;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {

    private Product product;

    @BeforeEach
    void setUp() {
        product = new Product();
    }

    @Test
    void testDefaultConstructor() {
        assertNull(product.id);
        assertNull(product.name);
        assertNull(product.description);
        assertNull(product.price);
        assertNull(product.stock);
    }

    @Test
    void testConstructorWithName() {
        Product p = new Product("Test Product");
        assertNull(p.id);
        assertEquals("Test Product", p.name);
        assertNull(p.description);
        assertNull(p.price);
        assertNull(p.stock);
    }

    @Test
    void testFullConstructor() {
        Product p = new Product(1L, "Product Name", "Product Description", 
                new BigDecimal("99.99"), 100);
        
        assertEquals(1L, p.id);
        assertEquals("Product Name", p.name);
        assertEquals("Product Description", p.description);
        assertEquals(new BigDecimal("99.99"), p.price);
        assertEquals(100, p.stock);
    }

    @Test
    void testSetId() {
        product.id = 123L;
        assertEquals(123L, product.id);
    }

    @Test
    void testSetName() {
        product.name = "Laptop";
        assertEquals("Laptop", product.name);
    }

    @Test
    void testSetDescription() {
        product.description = "High performance laptop";
        assertEquals("High performance laptop", product.description);
    }

    @Test
    void testSetPrice() {
        BigDecimal price = new BigDecimal("1299.99");
        product.price = price;
        assertEquals(price, product.price);
    }

    @Test
    void testSetStock() {
        product.stock = 50;
        assertEquals(50, product.stock);
    }

    @Test
    void testAllFieldsTogether() {
        product.id = 999L;
        product.name = "Smartphone";
        product.description = "Latest model";
        product.price = new BigDecimal("799.00");
        product.stock = 200;

        assertEquals(999L, product.id);
        assertEquals("Smartphone", product.name);
        assertEquals("Latest model", product.description);
        assertEquals(new BigDecimal("799.00"), product.price);
        assertEquals(200, product.stock);
    }

    @Test
    void testPriceWithZeroValue() {
        product.price = BigDecimal.ZERO;
        assertEquals(BigDecimal.ZERO, product.price);
    }

    @Test
    void testStockWithZeroValue() {
        product.stock = 0;
        assertEquals(0, product.stock);
    }

    @Test
    void testNegativeStock() {
        product.stock = -10;
        assertEquals(-10, product.stock);
    }

    @Test
    void testMultipleProductInstances() {
        Product p1 = new Product(1L, "Product1", "Desc1", BigDecimal.TEN, 10);
        Product p2 = new Product(2L, "Product2", "Desc2", BigDecimal.ONE, 20);

        assertNotSame(p1, p2);
        assertNotEquals(p1.id, p2.id);
        assertNotEquals(p1.name, p2.name);
    }

    @Test
    void testReplaceAllFields() {
        product.id = 1L;
        product.name = "Original";
        product.description = "Original desc";
        product.price = BigDecimal.TEN;
        product.stock = 100;

        product.id = 2L;
        product.name = "Updated";
        product.description = "Updated desc";
        product.price = BigDecimal.ONE;
        product.stock = 50;

        assertEquals(2L, product.id);
        assertEquals("Updated", product.name);
        assertEquals("Updated desc", product.description);
        assertEquals(BigDecimal.ONE, product.price);
        assertEquals(50, product.stock);
    }
}
