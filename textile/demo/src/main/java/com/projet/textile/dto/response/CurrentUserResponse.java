package com.projet.textile.dto.response;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

/** Utilisateur connecte : nom + role (ADMIN, MANAGER, OPERATOR, USER), sans le prefixe ROLE_. */
public class CurrentUserResponse {

    private String username;
    private String role;

    public CurrentUserResponse() {}

    public CurrentUserResponse(String username, String role) {
        this.username = username;
        this.role = role;
    }

    public static CurrentUserResponse from(Authentication authentication) {
        String role = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring("ROLE_".length()))
                .findFirst()
                .orElse("USER");
        return new CurrentUserResponse(authentication.getName(), role);
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
