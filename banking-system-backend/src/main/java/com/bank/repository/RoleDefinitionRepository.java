package com.bank.repository;

import com.bank.enums.Role;
import com.bank.model.RoleDefinition;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleDefinitionRepository extends JpaRepository<RoleDefinition, Long> {

    Optional<RoleDefinition> findByCode(Role code);
}
