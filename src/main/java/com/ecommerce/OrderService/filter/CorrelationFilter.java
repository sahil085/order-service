package com.ecommerce.OrderService.filter;

import com.ecommerce.OrderService.common.AppConstants;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

@Component
public class CorrelationFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        // ✅ Step 1: Read from Gateway
        String correlationId = req.getHeader(AppConstants.CORRELATION_ID);

        // ✅ Step 2: Fallback (if request bypasses gateway)
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }

        // ✅ Step 3: Put in MDC (for logging)
        MDC.put(AppConstants.CORRELATION_ID, correlationId);

        // ✅ Step 4: Return to client
        res.setHeader(AppConstants.CORRELATION_ID, correlationId);

        try {
            chain.doFilter(request, response);
        } finally {
            MDC.clear();
        }
    }
}