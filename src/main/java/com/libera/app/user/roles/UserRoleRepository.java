package com.libera.app.user.roles;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRoleRepository extends JpaRepository<UserRole, Long> {
	Optional<UserRole> findByName(String name);
}
