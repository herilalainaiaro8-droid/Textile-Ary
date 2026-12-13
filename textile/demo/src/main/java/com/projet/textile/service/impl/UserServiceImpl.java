package com.projet.textile.service.impl;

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
import com.projet.textile.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final AppUserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(AppUserRepository userRepository, UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserResponse create(UserRequest request) {
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new BusinessException("Le mot de passe est obligatoire pour creer un compte.");
        }
        if (this.userRepository.existsByUsernameIgnoreCase(request.getUsername())) {
            throw new ConflictException("Ce nom d'utilisateur existe deja : " + request.getUsername());
        }
        AppUser user = new AppUser(request.getUsername().trim(), this.passwordEncoder.encode(request.getPassword()),
                request.getRole(), request.getEnabled() == null || request.getEnabled());
        return this.userMapper.toResponse(this.userRepository.save(user));
    }

    @Override
    public UserResponse update(Long id, UserRequest request, String currentUsername) {
        AppUser user = this.findEntity(id);
        if (this.userRepository.existsByUsernameIgnoreCaseAndIdNot(request.getUsername(), id)) {
            throw new ConflictException("Ce nom d'utilisateur existe deja : " + request.getUsername());
        }
        boolean enabled = request.getEnabled() == null || request.getEnabled();
        boolean isSelf = user.getUsername().equalsIgnoreCase(currentUsername);
        if (isSelf && (!enabled || request.getRole() != user.getRole())) {
            throw new InvalidOperationException("Vous ne pouvez pas desactiver votre propre compte ni changer votre propre role.");
        }
        boolean loosesAdmin = user.getRole() == Role.ADMIN && user.isEnabled()
                && (request.getRole() != Role.ADMIN || !enabled);
        if (loosesAdmin) {
            this.ensureAnotherAdmin();
        }
        user.setUsername(request.getUsername().trim());
        user.setRole(request.getRole());
        user.setEnabled(enabled);
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(this.passwordEncoder.encode(request.getPassword()));
        }
        return this.userMapper.toResponse(this.userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getById(Long id) {
        return this.userMapper.toResponse(this.findEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> search(String username, Pageable pageable) {
        Page<AppUser> page = (username == null || username.isBlank())
                ? this.userRepository.findAll(pageable)
                : this.userRepository.findByUsernameContainingIgnoreCase(username, pageable);
        return page.map(this.userMapper::toResponse);
    }

    @Override
    public void delete(Long id, String currentUsername) {
        AppUser user = this.findEntity(id);
        if (user.getUsername().equalsIgnoreCase(currentUsername)) {
            throw new InvalidOperationException("Vous ne pouvez pas supprimer votre propre compte.");
        }
        if (user.getRole() == Role.ADMIN && user.isEnabled()) {
            this.ensureAnotherAdmin();
        }
        this.userRepository.delete(user);
    }

    private void ensureAnotherAdmin() {
        if (this.userRepository.countByRoleAndEnabledTrue(Role.ADMIN) <= 1) {
            throw new InvalidOperationException("Operation refusee : il doit rester au moins un administrateur actif.");
        }
    }

    private AppUser findEntity(Long id) {
        return this.userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouve avec l'id : " + id));
    }
}
