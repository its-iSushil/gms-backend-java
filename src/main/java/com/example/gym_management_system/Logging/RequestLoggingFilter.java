package com.example.gym_management_system.Logging;

import java.io.IOException;
import java.util.UUID;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class RequestLoggingFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String rid = UUID.randomUUID().toString().substring(0, 8);
        String http = request.getMethod() + " " + request.getRequestURI();
        RequestLogContext.put(rid, http);
        response.setHeader("X-Request-Id", rid);
        
        try {
            filterChain.doFilter(request, response);
        } finally {
            RequestLogContext.clear();
        }
    }
}