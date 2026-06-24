package com.rewardsystem.config;

import com.rewardsystem.entity.ApiKey;
import com.rewardsystem.exception.UnauthorizedException;
import com.rewardsystem.service.ApiKeyService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.codec.digest.DigestUtils;
import org.jspecify.annotations.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ApiKeyFilter extends OncePerRequestFilter {

    private final ApiKeyService apiKeyService;
    private static final AntPathMatcher pathMatcher = new AntPathMatcher();
    private final HandlerExceptionResolver handlerExceptionResolver;
    private static final List<String> EXCLUDED_PATHS = List.of(
            "/api/v1/apiKey/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/swagger-ui/index.html",
            "/v3/api-docs/**",
            "/webjars/**",
            "/swagger-resources/**",
            "/configuration/ui",
            "/configuration/security",
            "/error",
            "/actuator/**"
    );

    public ApiKeyFilter(ApiKeyService apiKeyService, HandlerExceptionResolver handlerExceptionResolver) {
        this.apiKeyService = apiKeyService;
        this.handlerExceptionResolver = handlerExceptionResolver;
    }

    @Override
    protected boolean shouldNotFilter(@NonNull HttpServletRequest request) {
        return EXCLUDED_PATHS.stream()
                .anyMatch(pattern -> pathMatcher.match(pattern, request.getServletPath()));

    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String key = request.getHeader("X-API-KEY");

            ApiKey apiKey = keyValidation(request, response, key);

            if (apiKey != null) {
                apiKey.setLastUsedAt(LocalDateTime.now());
                apiKeyService.save(apiKey);

                Authentication authentication = new UsernamePasswordAuthenticationToken(apiKey.getUserId(),
                        null, List.of());
                SecurityContextHolder.getContext().setAuthentication(authentication);
                filterChain.doFilter(request, response);
            }
        } catch (RuntimeException e) {
            throw new UnauthorizedException(e.getMessage());
        }
    }

    private ApiKey keyValidation(HttpServletRequest request, HttpServletResponse response, String key) {
        if (key == null || key.isBlank()) {
            handlerExceptionResolver.resolveException(request, response, null, new UnauthorizedException("Missing api key"));
            return null;
        }

        String hash = DigestUtils.sha256Hex(key);

        ApiKey apiKey = apiKeyService.findActiveByHash(hash);

        if (apiKey == null) {
            handlerExceptionResolver.resolveException(request, response, null, new UnauthorizedException("Invalid api Key"));
            return null;
        }

        if (apiKey.getExpiresAt() != null && apiKey.getExpiresAt().isBefore(LocalDateTime.now())) {
            handlerExceptionResolver.resolveException(request, response, null, new UnauthorizedException("Expired api key"));
            return null;
        }
        return apiKey;
    }
}
