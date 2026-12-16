package com.retail;
 
import org.junit.jupiter.api.Test;
 
import static org.junit.jupiter.api.Assertions.*;
 
public class OrderServiceTest {
 
    private final OrderService service = new OrderService();
 
    @Test
    void testCalculateTotal() {
 
        assertEquals(
            500.0,
            service.calculateTotal(100, 5)
        );
    }
 
    @Test
    void testZeroQuantity() {
 
        assertEquals(
            0.0,
            service.calculateTotal(100, 0)
        );
    }
 
    @Test
    void testNegativePrice() {
 
        assertThrows(
            IllegalArgumentException.class,
            () -> service.calculateTotal(-100, 2)
        );
    }
 
    @Test
    void testNegativeQuantity() {
 
        assertThrows(
            IllegalArgumentException.class,
            () -> service.calculateTotal(100, -2)
        );
    }
 
    @Test
    void testApplyDiscount() {
 
        assertEquals(
            900.0,
            service.applyDiscount(1000, 10)
        );
    }
 
    @Test
    void testInvalidDiscount() {
 
        assertThrows(
            IllegalArgumentException.class,
            () -> service.applyDiscount(1000, 110)
        );
    }
 
    @Test
    void testNegativeDiscountAmount() {
 
        assertThrows(
            IllegalArgumentException.class,
            () -> service.applyDiscount(-100, 10)
        );
    }
 
    @Test
    void testNegativeDiscountPercentage() {
 
        assertThrows(
            IllegalArgumentException.class,
            () -> service.applyDiscount(100, -5)
        );
    }
 
    @Test
    void testFreeShipping() {
 
        assertTrue(
            service.isEligibleForFreeShipping(1500)
        );
    }
 
    @Test
    void testNoFreeShipping() {
 
        assertFalse(
            service.isEligibleForFreeShipping(500)
        );
    }
 
    @Test
    void testShippingThreshold() {
 
        assertTrue(
            service.isEligibleForFreeShipping(1000)
        );
    }
}
