package com.auth.demo.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class ProtectedController {

    @GetMapping("/api/protected")
    public Map<String, Object> protectedRoute(Authentication authentication) {
        return Map.of(
                "message", "Access granted to protected route!",
                "username", authentication.getName(),
                "authorities", authentication.getAuthorities().toString()
        );
    }

    @GetMapping("/api/profile")
    public Map<String, Object> profile(Authentication authentication) {
        return Map.of(
                "username", authentication.getName(),
                "authorities", authentication.getAuthorities().toString()
        );
    }
}
