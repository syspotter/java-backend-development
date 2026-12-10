package com.example.shop;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    private final TokenService tokens;

    public AuthController(TokenService tokens) {
        this.tokens = tokens;
    }

    @PostMapping("/api/auth/token")
    TokenService.IssuedToken token(Authentication authentication) {
        return tokens.issue(authentication);
    }
}
