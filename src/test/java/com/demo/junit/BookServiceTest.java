package com.demo.junit;

import com.demo.model.Book;
import com.demo.repository.DataStore;
import com.demo.service.BookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BookServiceTest {

    private BookService bookService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        bookService = new BookService();
    }

    @Test
    void createValidBookNormalizesCodeToUpperCase() {
        Book book = bookService.create("bk-101", "Clean Architecture", 25000.0, 5, "Software");
        assertNotNull(book);
        assertEquals("BK-101", book.getCode());
        assertEquals("Clean Architecture", book.getTitle());
        assertEquals(25000.0, book.getPrice(), 0.01);
        assertEquals(5, book.getCopies());
    }

    @ParameterizedTest
    @CsvSource({
        "'', 'Valid Title', 10000, 1, 'IT'",
        "'BK-001', 'Duplicate Code', 10000, 1, 'IT'",
        "'BK-102', 'A', 10000, 1, 'IT'",
        "'BK-103', 'Valid Title', 0, 1, 'IT'",
        "'BK-104', 'Valid Title', 1000001, 1, 'IT'",
        "'BK-105', 'Valid Title', 10000, -1, 'IT'",
        "'BK-106', 'Valid Title', 10000, 1001, 'IT'"
    })
    void createInvalidBookThrowsIllegalArgumentException(
            String code, String title, double price, int copies, String category) {
        assertThrows(
                IllegalArgumentException.class,
                () -> bookService.create(code, title, price, copies, category)
        );
    }

    @Test
    void searchFiltersByKeywordCaseInsensitiveAndReturnsAllWhenBlank() {
        List<Book> all = bookService.search("  ");
        assertTrue(all.size() >= 5);

        List<Book> found = bookService.search("design");
        assertFalse(found.isEmpty());
        assertTrue(found.stream().anyMatch(b -> "BK-004".equalsIgnoreCase(b.getCode())));
    }

    @Test
    void updateExistingBookAndNonExistentThrowsException() {
        Book created = bookService.create("BK-200", "Old Title", 15000.0, 3, "Guide");
        Book updated = bookService.update(created.getId(), "BK-200", "New Title", 20000.0, 4, "Guide");
        assertEquals("New Title", updated.getTitle());
        assertEquals(20000.0, updated.getPrice(), 0.01);

        assertThrows(
                IllegalArgumentException.class,
                () -> bookService.update("non-existent-id", "BK-201", "Title", 15000.0, 2, "Guide")
        );
    }
}