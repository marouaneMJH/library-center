package com.fstm.fstcenter.web.filter;

import com.fstm.fstcenter.web.bean.AuthBean;

import jakarta.inject.Inject;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Filter to protect pages from unauthorized access.
 * Redirects to login page if user is not authenticated.
 */
@WebFilter(urlPatterns = {"*.xhtml"})
public class AuthenticationFilter implements Filter {

    @Inject
    private AuthBean authBean;

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // No initialization needed
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        String requestURI = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();
        
        // Allow access to login page and resources
        boolean isLoginPage = requestURI.endsWith("/login.xhtml");
        boolean isResource = requestURI.contains("/jakarta.faces.resource/");
        
        if (isLoginPage || isResource) {
            chain.doFilter(request, response);
            return;
        }
        
        // Check if user is logged in
        if (authBean == null || !authBean.isLoggedIn()) {
            httpResponse.sendRedirect(contextPath + "/login.xhtml");
            return;
        }
        
        // User is authenticated, proceed
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // No cleanup needed
    }
}
