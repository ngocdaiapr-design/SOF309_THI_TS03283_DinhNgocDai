package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    @Test
    void loginValidUserAndAdminCaseInsensitive() {
        User student = authService.login("student", "Student123");
        assertNotNull(student);
        assertEquals("student", student.getUsername());
        assertEquals("USER", student.getRole());
        assertTrue(student.isActive());

        User admin = authService.login("  ADMIN  ", "Admin123");
        assertNotNull(admin);
        assertEquals("ADMIN", admin.getRole());
    }

    @Test
    void loginLockedUserThrowsIllegalStateException() {
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> authService.login("locked", "Locked123")
        );
        assertEquals("Tài khoản đã bị khóa", ex.getMessage());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "WrongPass"})
    void loginInvalidCredentialsOrBlankReturnsNull(String input) {
        assertNull(authService.login(input, "Student123"));
        assertNull(authService.login("student", input));
    }

    @Test
    void registerValidUserCreatesActiveUserRole() {
        User created = authService.register("new_user01", "new01@example.com", "Pass1234", "Pass1234");
        assertNotNull(created);
        assertEquals("new_user01", created.getUsername());
        assertEquals("USER", created.getRole());
        assertTrue(created.isActive());
    }

    @Test
    void registerDuplicateUsernameOrMismatchPasswordThrowsIllegalArgumentException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register("admin", "other@example.com", "Pass1234", "Pass1234")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register("user02", "u02@example.com", "Pass1234", "Pass9999")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register("user03", "u03@example.com", "weak", "weak")
        );
    }
}