package com.demo.testng;

import com.demo.repository.DataStore;
import com.demo.servlet.RegisterServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class RegisterServletTestNG {

    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;
    @Mock private RequestDispatcher dispatcher;

    private AutoCloseable mocks;
    private RegisterServlet servlet;

    @BeforeMethod
    public void setUp() {
        DataStore.getInstance().reset();
        mocks = MockitoAnnotations.openMocks(this);
        servlet = new RegisterServlet();
    }

    @AfterMethod
    public void tearDown() throws Exception {
        mocks.close();
    }

    @Test(groups = {"regression"})
    public void postRegisterSuccessForwardsToLoginJsp() throws Exception {
        when(request.getParameter("username")).thenReturn("testng_user");
        when(request.getParameter("email")).thenReturn("testng@example.com");
        when(request.getParameter("password")).thenReturn("Pass1234");
        when(request.getParameter("confirmPassword")).thenReturn("Pass1234");
        when(request.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);

        servlet.doPost(request, response);

        verify(request).setAttribute(eq("success"), any());
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"regression"})
    public void postRegisterFailureForwardsToRegisterJsp() throws Exception {
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("email")).thenReturn("dup@example.com");
        when(request.getParameter("password")).thenReturn("Pass1234");
        when(request.getParameter("confirmPassword")).thenReturn("Pass1234");
        when(request.getRequestDispatcher("/WEB-INF/views/register.jsp")).thenReturn(dispatcher);

        servlet.doPost(request, response);

        verify(request).setAttribute(eq("error"), any());
        verify(dispatcher).forward(request, response);
    }
}