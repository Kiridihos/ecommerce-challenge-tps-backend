package com.ecommerce.backend.web;

import com.ecommerce.backend.service.AuthService;
import com.ecommerce.backend.web.dto.AuthResponse;
import com.ecommerce.backend.web.dto.LoginRequest;
import com.ecommerce.backend.web.dto.RegisterRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest req) {
        return ResponseEntity.ok(auth.register(req));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest req) {
        return ResponseEntity.ok(auth.login(req));
    }

    @GetMapping("/ping")
    public String ping() {return "ok"; }
}
