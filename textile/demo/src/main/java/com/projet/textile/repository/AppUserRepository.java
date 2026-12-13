package com.projet.textile.repository;

import com.projet.textile.entity.AppUser;
import com.projet.textile.entity.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByUsernameIgnoreCase(String username);

    boolean existsByUsernameIgnoreCase(String username);

    boolean existsByUsernameIgnoreCaseAndIdNot(String username, Long id);

    long countByRoleAndEnabledTrue(Role role);

    Page<AppUser> findByUsernameContainingIgnoreCase(String username, Pageable pageable);
}
