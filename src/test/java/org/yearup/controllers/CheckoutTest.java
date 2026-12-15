package org.yearup.controllers;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.data.OrderDao;
import org.yearup.data.ProfileDao;
import org.yearup.data.ShoppingCartDao;
import org.yearup.data.UserDao;
import org.yearup.models.Order;
import org.yearup.models.Product;
import org.yearup.models.Profile;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.models.User;

@ExtendWith(MockitoExtension.class)
class CheckoutTest {

    @Mock OrderDao orderDao;
    @Mock ShoppingCartDao shoppingCartDao;
    @Mock UserDao userDao;
    @Mock ProfileDao profileDao;
    @InjectMocks OrdersController controller;

    private final Principal principal = () -> "user";

    private ShoppingCart cartWith(int count) {
        ShoppingCart cart = new ShoppingCart();
        for (int id = 1; id <= count; id++) {
            Product product = new Product();
            product.setProductId(id);
            product.setPrice(new BigDecimal("10.00"));
            ShoppingCartItem item = new ShoppingCartItem();
            item.setProduct(product);
            cart.add(item);
        }
        return cart;
    }

    private void givenUserWithCart(int count) {
        when(userDao.getByUserName("user")).thenReturn(new User(1, "user", "x", "ROLE_USER"));
        when(shoppingCartDao.getByUserId(1)).thenReturn(cartWith(count));
        when(profileDao.getByUserId(1)).thenReturn(
                new Profile(1, "A", "B", "555", "a@b.com", "1 Main St", "Seattle", "WA", "98101"));
    }

    private void verifyLineItems(int expected) {
        verify(orderDao, times(expected)).addLineItem(anyInt(), anyInt(), any(), anyInt(), any());
    }

    // Loop testing: zero, one and many passes
     @Test
    void checkout_emptyCart_isRejected() {
        givenUserWithCart(0);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> controller.checkout(principal));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
        verify(orderDao, never()).createOrder(any());
    }
    @Test
    void checkout_oneItem_usesProfileAddressAndClearsCart() {
        givenUserWithCart(1);
        when(orderDao.createOrder(any())).thenAnswer(call -> call.getArgument(0));

        Order order = controller.checkout(principal);

        assertEquals("Seattle", order.getCity());
        assertEquals("WA", order.getState());
        assertEquals("98101", order.getZip());
        verifyLineItems(1);
        verify(shoppingCartDao).clearCart(1);
    }

    @Test
    void checkout_threeItems_addsThreeLineItems() {
        givenUserWithCart(3);
        when(orderDao.createOrder(any())).thenAnswer(call -> call.getArgument(0));

        controller.checkout(principal);

        verifyLineItems(3);
    }

    // Branch testing: the error path
    @Test
    void checkout_databaseError_returns500AndKeepsCart() {
        givenUserWithCart(1);
        when(orderDao.createOrder(any())).thenThrow(new RuntimeException("db error"));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> controller.checkout(principal));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, error.getStatus());
        verify(shoppingCartDao, never()).clearCart(anyInt());
    }

    @Test
    void cartTotal_emptyCart_isZero() {
        assertEquals(0, BigDecimal.ZERO.compareTo(cartWith(0).getTotal()));
    }

    @Test
    void cartTotal_threeItems_isSumOfLines() {
        assertEquals(0, new BigDecimal("30.00").compareTo(cartWith(3).getTotal()));
    }
        // Added after AI review: exact line item values
    @Test
    void checkout_lineItem_passesExactValues() {
        givenUserWithCart(1);
        ShoppingCartItem item = shoppingCartDao.getByUserId(1).get(1);
        item.setQuantity(3);
        item.setDiscountPercent(new BigDecimal("0.10"));
        when(orderDao.createOrder(any())).thenAnswer(call -> {
            Order order = call.getArgument(0);
            order.setOrderId(42);
            return order;
        });

        controller.checkout(principal);

        verify(orderDao).addLineItem(42, 1, new BigDecimal("10.00"), 3, new BigDecimal("0.10"));
    }

    // Added after AI review: order header values
    @Test
    void checkout_setsCompleteOrderHeader() {
        givenUserWithCart(1);
        when(orderDao.createOrder(any())).thenAnswer(call -> call.getArgument(0));

        Order order = controller.checkout(principal);

        assertEquals(1, order.getUserId());
        assertEquals(LocalDate.now(), order.getOrderDate());
        assertEquals("1 Main St", order.getShippingAddress());
        assertEquals(BigDecimal.ZERO, order.getShippingAmount());
    }
}