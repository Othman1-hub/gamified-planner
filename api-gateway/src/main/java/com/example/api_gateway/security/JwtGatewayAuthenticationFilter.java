package com.example.api_gateway.security;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Locale;
import java.util.Set;

@Component
public class JwtGatewayAuthenticationFilter implements GlobalFilter, Ordered {

    private static final Set<String> PROJECT_USER_ACCESS_ROLES = Set.of("ADMIN", "PROJECT_USER");
    private static final Set<String> ADMIN_ACCESS_ROLES = Set.of("ADMIN");

    private final AntPathMatcher pathMatcher = new AntPathMatcher();
    private final JwtTokenService jwtTokenService;

    public JwtGatewayAuthenticationFilter(JwtTokenService jwtTokenService) {
        this.jwtTokenService = jwtTokenService;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        HttpMethod method = request.getMethod();

        if (isPublicEndpoint(path)) {
            return chain.filter(exchange);
        }

        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        String token = authHeader.substring(7);
        if (!jwtTokenService.isValid(token)) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        String role = normalizeRole(jwtTokenService.extractRole(token));
        if (!isAllowedForEndpoint(path, method, role)) {
            exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
            return exchange.getResponse().setComplete();
        }

        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return -100;
    }

    private boolean isPublicEndpoint(String path) {
        return pathMatcher.match("/api/auth/**", path);
    }

    private boolean isAllowedForEndpoint(String path, HttpMethod method, String role) {
        if (role == null) {
            return false;
        }

        if (pathMatcher.match("/api/users/**", path)) {
            return ADMIN_ACCESS_ROLES.contains(role);
        }

        if (HttpMethod.POST.equals(method) && pathMatcher.match("/api/projects", path)) {
            return PROJECT_USER_ACCESS_ROLES.contains(role);
        }

        if (HttpMethod.GET.equals(method) && pathMatcher.match("/api/projects/**", path)) {
            return PROJECT_USER_ACCESS_ROLES.contains(role);
        }

        if (HttpMethod.POST.equals(method) && pathMatcher.match("/api/tasks/project/**", path)) {
            return PROJECT_USER_ACCESS_ROLES.contains(role);
        }

        if (HttpMethod.POST.equals(method) && pathMatcher.match("/api/tasks/*/complete", path)) {
            return PROJECT_USER_ACCESS_ROLES.contains(role);
        }

        if (pathMatcher.match("/api/gamification/**", path)) {
            return PROJECT_USER_ACCESS_ROLES.contains(role);
        }

        if (pathMatcher.match("/api/notifications/**", path)) {
            return PROJECT_USER_ACCESS_ROLES.contains(role);
        }

        return PROJECT_USER_ACCESS_ROLES.contains(role);
    }

    private String normalizeRole(String role) {
        if (role == null || role.isBlank()) {
            return null;
        }

        String normalized = role.trim().toUpperCase(Locale.ROOT);
        if (normalized.startsWith("ROLE_")) {
            return normalized.substring("ROLE_".length());
        }

        return normalized;
    }
}
