package com.roomio.role.repository;

import com.roomio.role.entity.Role;
import com.roomio.role.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    boolean existsByName(RoleName name);

    Optional<Role> findByName(RoleName name);
}
