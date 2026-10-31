package com.shop.order.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class MdcLoggingFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        try {
            MDC.put("correlationId", request.getHeader("X-Correlation-ID"));
            MDC.put("transactionId", request.getHeader("X-Transaction-ID"));
            MDC.put("requestId", request.getHeader("X-Request-ID"));

            filterChain.doFilter(request, response);

        } finally {
            MDC.clear();
        }
    }
}