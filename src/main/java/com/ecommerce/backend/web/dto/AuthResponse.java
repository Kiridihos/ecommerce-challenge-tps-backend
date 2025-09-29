package com.ecommerce.backend.web.dto;

import com.ecommerce.backend.security.Role;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Set;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthResponse {
    private String token;
    private Long expiresAtEpochMillis;
    private String username;
    private Set<Role> roles;

    // Constructores
    public AuthResponse(){

    }

    public AuthResponse(String token, Long expiresAtEpochMillis, String username, Set<Role> roles) {
        this.token = token;
        this.expiresAtEpochMillis = expiresAtEpochMillis;
        this.username = username;
        this.roles = roles;
    }

    //Getters and Setters
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public Long getExpiresAtEpochMillis() { return expiresAtEpochMillis; }
    public void setExpiresAtEpochMillis(Long expiresAtEpochMillis) { this.expiresAtEpochMillis = expiresAtEpochMillis; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public Set<Role> getRoles() { return roles; }
    public void setRoles(Set<Role> roles) { this.roles = roles; }
}
