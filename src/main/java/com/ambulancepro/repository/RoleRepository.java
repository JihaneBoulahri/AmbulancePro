package com.ambulancepro.repository;

import com.ambulancepro.domain.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {

    java.util.Optional<Role> findByCode(com.ambulancepro.domain.CodeRole code);
}
