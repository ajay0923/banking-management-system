package com.bank.config;

import com.bank.enums.Role;
import com.bank.model.RoleDefinition;
import com.bank.repository.RoleDefinitionRepository;
import java.util.Locale;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedRoles(RoleDefinitionRepository roleDefinitionRepository) {
        return args -> {
            for (Role role : Role.values()) {
                roleDefinitionRepository.findByCode(role)
                        .orElseGet(() -> roleDefinitionRepository.save(new RoleDefinition(role, role.name().toLowerCase(Locale.ROOT))));
            }
        };
    }
}
