package com.ecommerce.backend.service;

import com.ecommerce.backend.model.User;
import com.ecommerce.backend.repository.UserRepository;
import com.ecommerce.backend.security.JwtService;
import com.ecommerce.backend.security.Role;
import com.ecommerce.backend.web.dto.AuthResponse;
import com.ecommerce.backend.web.dto.LoginRequest;
import com.ecommerce.backend.web.dto.RegisterRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.authentication.BadCredentialsException;

import java.util.Map;
import java.util.Set;

@Service
public class AuthService {
    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final JwtService jwt;

    public AuthService(UserRepository repo, PasswordEncoder encoder, AuthenticationManager authManager, JwtService jwt) {
        this.repo = repo;
        this.encoder = encoder;
        this.authManager = authManager;
        this.jwt = jwt;
    }

    public AuthResponse register(RegisterRequest req) {
        if (repo.existsByUsername(req.getUsername())) throw new IllegalArgumentException("Nombre de usuario ya existe");
        if (repo.existsByEmail(req.getEmail())) throw new IllegalArgumentException("Email ya existe");

        User u = new User();
        u.setUsername(req.getUsername());
        u.setEmail(req.getEmail());
        u.setPassword(encoder.encode(req.getPassword()));
        u.setEnabled(true);
        u.setRoles(Set.of(Role.USER));
        repo.save(u);

        UserDetails ud = org.springframework.security.core.userdetails.User
                .withUsername(u.getUsername())
                .password(u.getPassword())
                .authorities(u.getRoles().stream().map(role -> "ROLE_" + role.name()).toArray(String[]::new))
                .build();
        String token = jwt.generateToken(ud, Map.of("roles", u.getRoles()));
        long exp = System.currentTimeMillis() + (1000L * 60 * 120);
        return new AuthResponse(token, exp, u.getUsername(), u.getRoles());
    }

    public AuthResponse login(LoginRequest req) {
        // Validar las credenciales con AuthenticationManager
        authManager.authenticate(new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword()));

        User u = repo.findByUsername(req.getUsername())
                .orElseThrow(() -> new IllegalStateException("Usuario autenticado pero no encontrado en la Base de datos"));
        UserDetails ud = org.springframework.security.core.userdetails.User
                .withUsername(u.getUsername())
                .password(u.getPassword())
                .authorities(u.getRoles().stream().map(role -> "ROLE_" + role.name()).toArray(String[]::new))
                .build();
        String token = jwt.generateToken(ud, Map.of("roles", u.getRoles()));
        long exp = System.currentTimeMillis() + (1000L * 60 * 120);
        return new AuthResponse(token, exp, u.getUsername(), u.getRoles());
    }
}
