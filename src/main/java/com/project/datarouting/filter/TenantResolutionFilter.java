package com.project.datarouting.filter;

import com.project.datarouting.context.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)   // after AuthFilter sets security context
public class TenantResolutionFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(TenantResolutionFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain)
            throws ServletException, IOException {

        try {
            String tenantId = resolveTenant(request);

            if (tenantId == null || tenantId.isBlank()) {
                response.sendError(HttpStatus.BAD_REQUEST.value(),
                        "Tenant identifier missing");
                return;
            }

            // Validate — never trust raw input for schema name
            if (!isValidTenantId(tenantId)) {
                response.sendError(HttpStatus.BAD_REQUEST.value(),
                        "Invalid tenant identifier");
                return;
            }

            TenantContext.setTenantId(tenantId);
            chain.doFilter(request, response);

        } finally {
            TenantContext.clear();   // critical — always clean up ThreadLocal
        }
    }

    private String resolveTenant(HttpServletRequest request) {
        return request.getHeader("X-Tenant-Id");
    }

    private boolean isValidTenantId(String tenantId) {
        // Only allow safe schema name characters — prevent SQL injection
        return tenantId.matches("^[a-z0-9_]{1,63}$");
    }
}
