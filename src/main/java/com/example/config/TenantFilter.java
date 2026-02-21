package com.example.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.example.repository.TenantRepository;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Locale;

@Component
public class TenantFilter extends OncePerRequestFilter {

    private final TenantRepository tenantRepository;

    public TenantFilter(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        // Resolve o tenant a partir do subdominio (ex: empresa1.meusistema.com)
        String tenant = resolveTenantFromHost(request.getServerName());
        if (!"public".equals(tenant) && !tenantRepository.existsActiveBySubdomain(tenant)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Tenant nao encontrado");
            return;
        }

        try {
            TenantContext.setTenant(tenant);
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }

    private String resolveTenantFromHost(String serverName) {
        if (serverName == null) {
            return "public";
        }

        String host = serverName.toLowerCase(Locale.ROOT);
        if ("localhost".equals(host) || "127.0.0.1".equals(host) || "::1".equals(host)) {
            return "public";
        }

        int dotIndex = host.indexOf('.');
        if (dotIndex <= 0) {
            return "public";
        }

        return host.substring(0, dotIndex);
    }
}
