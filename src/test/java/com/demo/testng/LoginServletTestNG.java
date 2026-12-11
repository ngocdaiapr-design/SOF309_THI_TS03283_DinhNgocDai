package com.demo.testng;

import com.demo.repository.DataStore;
import com.demo.servlet.LoginServlet;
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

public class LoginServletTestNG {

    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;
    @Mock private HttpSession session;
    @Mock private RequestDispatcher dispatcher;

    private AutoCloseable mocks;
    private LoginServlet servlet;

    @BeforeMethod
    public void setUp() {
        DataStore.getInstance().reset();
        mocks = MockitoAnnotations.openMocks(this);
        servlet = new LoginServlet();
    }

    @AfterMethod
    public void tearDown() throws Exception {
        mocks.close();
    }

    @Test(groups = {"smoke", "regression"})
    public void postLoginSuccessRedirectsToBooks() throws Exception {
        when(request.getParameter("username")).thenReturn("student");
        when(request.getParameter("password")).thenReturn("Student123");
        when(request.getSession(true)).thenReturn(session);
        when(request.getSession()).thenReturn(session);

        servlet.doPost(request, response);

        verify(session).setAttribute(eq("currentUser"), any());
        verify(response).sendRedirect(contains("/books"));
    }

    @Test(groups = {"regression"})
    public void postLoginFailureForwardsToLoginJsp() throws Exception {
        when(request.getParameter("username")).thenReturn("student");
        when(request.getParameter("password")).thenReturn("WrongPass");
        when(request.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);

        servlet.doPost(request, response);

        verify(request).setAttribute(eq("error"), any());
        verify(dispatcher).forward(request, response);
    }
}