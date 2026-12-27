package com.shopping.service;

import com.shopping.model.CartItem;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CartServiceTest {
    @Test
    void totalsCartItemsWithExactDecimalArithmetic() {
        CartItem first = new CartItem();
        first.setPrice(new BigDecimal("19.99"));
        first.setQuantity(3);

        CartItem second = new CartItem();
        second.setPrice(new BigDecimal("0.10"));
        second.setQuantity(1);

        assertEquals(new BigDecimal("60.07"), new CartService().getTotal(List.of(first, second)));
    }
}
