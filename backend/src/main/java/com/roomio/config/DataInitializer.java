package com.roomio.config;

import com.roomio.role.entity.Role;
import com.roomio.role.enums.RoleName;
import com.roomio.role.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    public DataInitializer(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public void run(String... args) {

        for (RoleName roleName : RoleName.values()) {

            if (!roleRepository.existsByName(roleName)) {

                Role role = new Role();
                role.setName(roleName);

                roleRepository.save(role);
            }
        }

        System.out.println("RoomIO default roles initialized successfully.");
    }
}
