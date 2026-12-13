package com.projet.textile.dto.request;

import com.projet.textile.entity.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Creation / mise a jour d'un compte. Le mot de passe est obligatoire a la creation, optionnel ensuite. */
public class UserRequest {

    @NotBlank(message = "Le nom d'utilisateur est obligatoire")
    @Size(min = 3, max = 50, message = "Le nom d'utilisateur doit contenir entre 3 et 50 caracteres")
    @Pattern(regexp = "^[A-Za-z0-9._-]+$", message = "Le nom d'utilisateur ne peut contenir que lettres, chiffres, '.', '_' et '-'")
    private String username;

    @Size(min = 6, max = 100, message = "Le mot de passe doit contenir entre 6 et 100 caracteres")
    private String password;

    @NotNull(message = "Le role est obligatoire")
    private Role role;

    private Boolean enabled = Boolean.TRUE;

    public UserRequest() {}
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }
}
