package com.library.LibraryStatefull.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.io.IOException;

/**
 * Фильтр для логирования запросов.
 * Внедрение зависимостей через конструктор убрано для простоты.
 */
@Component
@Order(1)
@Slf4j
public class IdempotencyFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String requestId = httpRequest.getHeader("X-Request-ID");
        if (requestId == null) {
            requestId = "no-request-id";
        }

        log.info("Incoming {} request to {} (Request-ID: {})",
                httpRequest.getMethod(),
                httpRequest.getRequestURI(),
                requestId);

        long startTime = System.currentTimeMillis();

        try {
            chain.doFilter(request, response);
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            log.info("Request {} completed in {} ms with status {}",
                    requestId, duration, httpResponse.getStatus());
        }
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        log.info("IdempotencyFilter initialized");
    }

    @Override
    public void destroy() {
        log.info("IdempotencyFilter destroyed");
    }
}