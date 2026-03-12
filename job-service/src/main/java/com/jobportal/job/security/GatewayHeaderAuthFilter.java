package com.jobportal.job.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

/**
 * Trusts X-User-Id and X-User-Role headers set by the API Gateway after JWT validation.
 * All downstream services use this pattern instead of re-validating JWT.
 */
@Component
@Slf4j
public class GatewayHeaderAuthFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String userId = request.getHeader("X-User-Id");
        String userRole = request.getHeader("X-User-Role");

        if (userId != null && userRole != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                var authority = new SimpleGrantedAuthority("ROLE_" + userRole);
                var auth = new UsernamePasswordAuthenticationToken(
                        UUID.fromString(userId), null, List.of(authority));
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (Exception e) {
                log.warn("Failed to set auth from gateway headers: {}", e.getMessage());
            }
        }

        filterChain.doFilter(request, response);
    }
}
