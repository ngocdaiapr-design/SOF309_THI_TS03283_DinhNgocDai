package com.demo.selenium.tests;

import com.demo.selenium.pages.BooksPage;
import com.demo.selenium.pages.LoginPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BookCrudSeleniumTest extends BaseSeleniumTest {

    private BooksPage booksPage;

    @BeforeEach
    void loginFirst() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login("admin", "Admin123");
        booksPage = new BooksPage(driver);
    }

    @Test
    void createBookAppearsInTable() {
        String code = "BK-" + (System.currentTimeMillis() % 1000000);
        booksPage.createBook(code, "Selenium Testing Guide", "30000", "4", "QA");

        assertFalse(booksPage.getSuccessMessage().isEmpty());
        assertEquals(1, booksPage.getRowsByCode(code).size());
        extentTest.pass("Tạo mới sách thành công: " + code);
    }

    @Test
    void searchBookFiltersResults() {
        booksPage.search("BK-004");
        assertTrue(booksPage.getRowCount() >= 1);
        assertEquals(1, booksPage.getRowsByCode("BK-004").size());
        extentTest.pass("Tìm kiếm theo mã BK-004 chính xác.");
    }

    @Test
    void editBookUpdatesTitle() {
        String code = "BK-" + (System.currentTimeMillis() % 1000000);
        booksPage.createBook(code, "Initial Book Title", "20000", "2", "Tech");
        booksPage.clickEditForCode(code);
        booksPage.updateTitleAndSave("Updated Book Title");

        assertFalse(booksPage.getSuccessMessage().isEmpty());
        assertTrue(booksPage.getRowsByCode(code).get(0).getText().contains("Updated Book Title"));
        extentTest.pass("Cập nhật tên sách thành công: " + code);
    }

    @Test
    void deleteBookRemovesRowFromTable() {
        String code = "BK-" + (System.currentTimeMillis() % 1000000);
        booksPage.createBook(code, "Book To Delete", "15000", "1", "Temp");
        assertEquals(1, booksPage.getRowsByCode(code).size());

        booksPage.clickDeleteForCode(code);
        assertFalse(booksPage.getSuccessMessage().isEmpty());
        assertEquals(0, booksPage.getRowsByCode(code).size());
        extentTest.pass("Xóa sách thành công: " + code);
    }
}