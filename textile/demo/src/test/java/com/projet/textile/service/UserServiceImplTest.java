package com.projet.textile.service;

import com.projet.textile.dto.request.UserRequest;
import com.projet.textile.dto.response.UserResponse;
import com.projet.textile.entity.AppUser;
import com.projet.textile.entity.Role;
import com.projet.textile.exception.BusinessException;
import com.projet.textile.exception.ConflictException;
import com.projet.textile.exception.InvalidOperationException;
import com.projet.textile.exception.ResourceNotFoundException;
import com.projet.textile.mapper.UserMapper;
import com.projet.textile.repository.AppUserRepository;
import com.projet.textile.service.impl.UserServiceImpl;
import com.projet.textile.support.FakeRepositories;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

class UserServiceImplTest {

    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private AppUserRepository repository;
    private UserService service;

    @BeforeEach
    void setUp() {
        this.repository = FakeRepositories.users(
                new AppUser("admin", this.encoder.encode("admin123"), Role.ADMIN, true),
                new AppUser("manager", this.encoder.encode("manager123"), Role.MANAGER, true));
        this.service = new UserServiceImpl(this.repository, new UserMapper(), this.encoder);
    }

    private UserRequest request(String username, String password, Role role) {
        UserRequest r = new UserRequest();
        r.setUsername(username);
        r.setPassword(password);
        r.setRole(role);
        return r;
    }

    @Test
    void creationEncodeLeMotDePasse() {
        UserResponse u = this.service.create(request("sio1", "secret12", Role.OPERATOR));
        assertEquals(Role.OPERATOR, u.getRole());
        AppUser stored = this.repository.findById(u.getId()).orElseThrow();
        assertNotEquals("secret12", stored.getPassword());
        assertTrue(this.encoder.matches("secret12", stored.getPassword()));
    }

    @Test
    void creationRefuseDoublonEtMotDePasseVide() {
        assertThrows(ConflictException.class, () -> this.service.create(request("ADMIN", "secret12", Role.USER)));
        assertThrows(BusinessException.class, () -> this.service.create(request("nouveau", " ", Role.USER)));
    }

    @Test
    void miseAJourSansMotDePasseConserveLAncien() {
        AppUser manager = this.repository.findByUsernameIgnoreCase("manager").orElseThrow();
        String ancien = manager.getPassword();
        this.service.update(manager.getId(), request("manager", null, Role.OPERATOR), "admin");
        AppUser apres = this.repository.findById(manager.getId()).orElseThrow();
        assertEquals(Role.OPERATOR, apres.getRole());
        assertEquals(ancien, apres.getPassword());
    }

    @Test
    void impossibleDeSeSupprimerOuDeRetirerSonPropreRole() {
        AppUser admin = this.repository.findByUsernameIgnoreCase("admin").orElseThrow();
        assertThrows(InvalidOperationException.class, () -> this.service.delete(admin.getId(), "admin"));
        assertThrows(InvalidOperationException.class,
                () -> this.service.update(admin.getId(), request("admin", null, Role.USER), "admin"));
    }

    @Test
    void ilDoitToujoursResterUnAdministrateurActif() {
        this.service.create(request("admin2", "secret12", Role.ADMIN));
        AppUser admin = this.repository.findByUsernameIgnoreCase("admin").orElseThrow();
        AppUser admin2 = this.repository.findByUsernameIgnoreCase("admin2").orElseThrow();
        // admin2 supprime admin : autorise (il reste admin2)
        this.service.delete(admin.getId(), "admin2");
        // le dernier admin ne peut plus etre supprime ni retrograde par un autre compte
        this.service.create(request("autre", "secret12", Role.MANAGER));
        assertThrows(InvalidOperationException.class, () -> this.service.delete(admin2.getId(), "autre"));
        assertThrows(InvalidOperationException.class,
                () -> this.service.update(admin2.getId(), request("admin2", null, Role.USER), "autre"));
    }

    @Test
    void utilisateurInconnu() {
        assertThrows(ResourceNotFoundException.class, () -> this.service.getById(999L));
    }
}
