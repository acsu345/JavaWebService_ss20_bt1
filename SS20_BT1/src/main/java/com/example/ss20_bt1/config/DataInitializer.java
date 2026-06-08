package com.example.ss20_bt1.config;

import com.example.ss20_bt1.model.Employee;
import com.example.ss20_bt1.model.Role;
import com.example.ss20_bt1.repository.EmployeeRepository;
import com.example.ss20_bt1.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final EmployeeRepository employeeRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (roleRepository.count() == 0) {
            Role adminRole = Role.builder().name("ROLE_ADMIN").build();
            Role userRole = Role.builder().name("ROLE_USER").build();
            roleRepository.save(adminRole);
            roleRepository.save(userRole);

            Employee admin = Employee.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .active(true)
                    .roles(Set.of(adminRole, userRole))
                    .build();
            employeeRepository.save(admin);

            Employee user = Employee.builder()
                    .username("user")
                    .password(passwordEncoder.encode("user123"))
                    .active(true)
                    .roles(Set.of(userRole))
                    .build();
            employeeRepository.save(user);
            
            System.out.println("Data Initialized: admin/admin123 and user/user123");
        }
    }
}
