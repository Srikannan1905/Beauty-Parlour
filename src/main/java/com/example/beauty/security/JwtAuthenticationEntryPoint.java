package com.example.beauty.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationEntryPoint.class);

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException, ServletException {
        logger.debug("Unauthorized access attempt: {}", authException.getMessage());
        
        String requestUri = request.getRequestURI();
        
        // For API requests, return JSON error
        if (requestUri.startsWith("/api/")) {
            response.setContentType("application/json");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\": \"Unauthorized\", \"message\": \"Please login to access this resource\"}");
        } else {
            // For web requests, redirect to login page with return URL
            String returnUrl = requestUri;
            if (request.getQueryString() != null) {
                returnUrl += "?" + request.getQueryString();
            }
            response.sendRedirect("/login?returnUrl=" + java.net.URLEncoder.encode(returnUrl, "UTF-8"));
        }
    }
}
