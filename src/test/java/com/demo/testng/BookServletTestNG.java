package com.demo.testng;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.servlet.BookServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class BookServletTestNG {

    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;
    @Mock private HttpSession session;
    @Mock private RequestDispatcher dispatcher;

    private AutoCloseable mocks;
    private BookServlet servlet;

    @BeforeMethod
    public void setUp() {
        DataStore.getInstance().reset();
        mocks = MockitoAnnotations.openMocks(this);
        servlet = new BookServlet();
    }

    @AfterMethod
    public void tearDown() throws Exception {
        mocks.close();
    }

    @Test(groups = {"smoke", "regression"})
    public void getBooksWithoutLoginRedirectsToLogin() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        servlet.doGet(request, response);

        verify(response).sendRedirect(contains("/login"));
    }

    @Test(groups = {"regression"})
    public void postBooksWithoutLoginRedirectsToLogin() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        servlet.doPost(request, response);

        verify(response).sendRedirect(contains("/login"));
    }

    @Test(groups = {"regression"})
    public void getBooksAuthenticatedForwardsToBooksJsp() throws Exception {
        User mockUser = new User();
        mockUser.setUsername("student");
        mockUser.setRole("USER");
        mockUser.setActive(true);

        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(mockUser);
        when(request.getRequestDispatcher("/WEB-INF/views/books.jsp")).thenReturn(dispatcher);

        servlet.doGet(request, response);

        verify(dispatcher).forward(request, response);
    }
}