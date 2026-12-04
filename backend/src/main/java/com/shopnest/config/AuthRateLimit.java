package com.shopnest.config;

import com.shopnest.controller.AuthController;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Component
public class AuthRateLimit implements HandlerInterceptor, WebMvcConfigurer {
    private static final int REQUESTS_PER_MINUTE = 20;
    private static final int MAX_CLIENTS = 4096;
    private final Map<String, Integer> counts = new HashMap<>();
    private long windowStart = System.nanoTime();

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this);
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        if (!(handler instanceof HandlerMethod method) || method.getBeanType() != AuthController.class) {
            return true;
        }
        long retry = retryAfterSeconds(request.getRemoteAddr());
        if (retry == 0) return true;
        response.setStatus(429);
        response.setHeader("Retry-After", Long.toString(retry));
        response.setContentType("application/json");
        response.getWriter().write("{\"message\":\"Too many authentication requests. Try again shortly.\"}");
        return false;
    }

    private synchronized long retryAfterSeconds(String client) {
        long now = System.nanoTime();
        long elapsed = TimeUnit.NANOSECONDS.toSeconds(now - windowStart);
        if (elapsed >= 60) {
            counts.clear();
            windowStart = now;
            elapsed = 0;
        }
        int count = counts.getOrDefault(client, 0);
        if (count >= REQUESTS_PER_MINUTE || (count == 0 && counts.size() >= MAX_CLIENTS)) {
            return 60 - elapsed;
        }
        counts.put(client, count + 1);
        return 0;
    }
}
