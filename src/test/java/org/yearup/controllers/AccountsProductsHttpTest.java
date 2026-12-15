package org.yearup.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.yearup.data.*;
import org.yearup.models.*;
import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AccountsProductsHttpTest {

    UserDao users;
    ProfileDao profiles;
    ProductDao products;
    MockMvc mvc;

    @BeforeEach
    void setup() {
        users = mock(UserDao.class);
        profiles = mock(ProfileDao.class);
        products = mock(ProductDao.class);

        mvc = MockMvcBuilders.standaloneSetup(
            new AuthenticationController(null, null, users, profiles),
            new ProductsController(products)
        ).build();
    }

    void register(String confirm, String role, int expected)
            throws Exception {
        mvc.perform(post("/register")
            .contentType("application/json")
            .content("{\"username\":\"test_account\","
                + "\"password\":\"test-password\","
                + "\"confirmPassword\":\"" + confirm + "\","
                + "\"role\":\"" + role + "\"}"))
            .andExpect(status().is(expected));
    }

    @Test
    void validRegistration() throws Exception {
        when(users.create(any(User.class)))
            .thenReturn(new User(42, "test_account", "", "USER"));
        register("test-password", "USER", 201);
    }

    @Test
    void duplicateRegistration() throws Exception {
        when(users.exists("test_account")).thenReturn(true);
        register("test-password", "USER", 400);
    }

    @Test
    void passwordMismatch() throws Exception {
        register("wrong-password", "USER", 400);
    }

    @Test
    void adminRegistration() throws Exception {
        register("test-password", "ADMIN", 400);
    }

    Product product(int price) {
        Product p = new Product();
        p.setPrice(BigDecimal.valueOf(price));
        return p;
    }

    @Test
    void validPriceRange() throws Exception {
        when(products.search(null, new BigDecimal("20"),
            new BigDecimal("50"), null))
            .thenReturn(List.of(product(30)));

        mvc.perform(get("/products")
            .param("minPrice", "20")
            .param("maxPrice", "50"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].price").value(30));

        verify(products).search(null, new BigDecimal("20"),
            new BigDecimal("50"), null);
    }

    @Test
    void emptyPriceRange() throws Exception {
        when(products.search(null, new BigDecimal("70"),
            new BigDecimal("90"), null))
            .thenReturn(List.of());

        mvc.perform(get("/products")
            .param("minPrice", "70")
            .param("maxPrice", "90"))
            .andExpect(status().isOk())
            .andExpect(content().json("[]"));
    }

    @Test
    void invalidPrice() throws Exception {
        mvc.perform(get("/products")
            .param("minPrice", "abc"))
            .andExpect(status().isBadRequest());
        verifyNoInteractions(products);
    }

    @Test
    void noPriceFilter() throws Exception {
        when(products.search(null, null, null, null))
            .thenReturn(List.of(product(10), product(30), product(60)));

        mvc.perform(get("/products"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(3));
    }
}
