package com.demo.selenium.tests;

import com.demo.selenium.pages.BooksPage;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthSeleniumTest extends BaseSeleniumTest {

    @Test
    void registerNewUserSuccess() {
        String suffix = String.valueOf(System.currentTimeMillis() % 1000000);
        String username = "u" + suffix;
        String email = "u" + suffix + "@test.com";

        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(BASE_URL);
        registerPage.register(username, email, "Pass1234", "Pass1234");

        assertTrue(driver.getCurrentUrl().contains("/login") || !registerPage.getSuccessMessage().isEmpty());
        extentTest.pass("Đăng ký thành công với user: " + username);
    }

    @Test
    void registerPasswordMismatchShowsError() {
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(BASE_URL);
        registerPage.register("mismatch_u", "mismatch@test.com", "Pass1234", "Different123");

        assertFalse(registerPage.getErrorMessage().isEmpty());
        assertEquals("mismatch_u", registerPage.getUsernameValue());
        extentTest.pass("Hiển thị lỗi và giữ username khi mật khẩu xác nhận không khớp.");
    }

    @Test
    void loginValidUserNavigatesToBooks() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login("student", "Student123");

        assertTrue(driver.getCurrentUrl().contains("/books"));
        BooksPage booksPage = new BooksPage(driver);
        assertFalse(booksPage.getWelcomeText().isEmpty());
        extentTest.pass("Đăng nhập thành công và chuyển sang /books.");
    }

    @Test
    void loginLockedAccountShowsError() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login("locked", "Locked123");

        assertTrue(driver.getCurrentUrl().contains("/login"));
        assertFalse(loginPage.getErrorMessage().isEmpty());
        extentTest.pass("Tài khoản bị khóa hiển thị thông báo lỗi.");
    }
}