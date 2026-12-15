package org.yearup.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.data.UserDao;
import org.yearup.data.ProfileDao;
import org.yearup.data.ProductDao;
import org.yearup.models.User;
import org.yearup.models.Profile;
import org.yearup.models.authentication.RegisterUserDto;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AccountsProductsTest {
    private final UserDao users = mock(UserDao.class);
    private final ProfileDao profiles = mock(ProfileDao.class);
    private final AuthenticationController auth = new AuthenticationController(null, null, users, profiles);

    private RegisterUserDto registration() {
        RegisterUserDto dto = new RegisterUserDto();
        dto.setUsername("test_account");
        dto.setPassword("test-password");
        dto.setConfirmPassword("test-password");
        dto.setRole("USER");
        return dto;
    }

    @Test
    void newUserCreatesProfileAndReturnsCreated() {
        User saved = new User(42, "test_account", "", "USER");
        when(users.exists("test_account")).thenReturn(false);
        when(users.create(any(User.class))).thenReturn(saved);
        var response = auth.register(registration());
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertSame(saved, response.getBody());
        verify(profiles).create(argThat((Profile p) -> p.getUserId() == 42));
    }

    @Test
    void duplicateUsernameReturnsBadRequestWithoutWrites() {
        when(users.exists("test_account")).thenReturn(true);
        var error = assertThrows(ResponseStatusException.class, () -> auth.register(registration()));
        verify(users, never()).create(any(User.class));
        verifyNoInteractions(profiles);
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
    }

    @Test
    void missingProductReturnsNotFound() {
        ProductDao products = mock(ProductDao.class);
        when(products.getById(999)).thenReturn(null);
        var controller = new ProductsController(products);
        var error = assertThrows(ResponseStatusException.class, () -> controller.getById(999));
        verify(products).getById(999);
        assertEquals(HttpStatus.NOT_FOUND, error.getStatus());
    }

    @Test
    void rejectAdminRegistration() {
        var dto = registration();
        dto.setRole("ADMIN");
        var error = assertThrows(
            ResponseStatusException.class,
            () -> auth.register(dto));
        assertEquals(HttpStatus.BAD_REQUEST,
            error.getStatus());
        verifyNoInteractions(users, profiles);
    }

    @Test
    void rejectPasswordMismatch() {
        var dto = registration();
        dto.setConfirmPassword("different-password");
        var error = assertThrows(
            ResponseStatusException.class,
            () -> auth.register(dto));
        assertEquals(HttpStatus.BAD_REQUEST,
            error.getStatus());
        verifyNoInteractions(users, profiles);
    }
}
