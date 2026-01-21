package com.taskmanagement.config;

import com.taskmanagement.model.entity.User;
import com.taskmanagement.model.enums.Role;
import com.taskmanagement.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            log.info("Initializing database with seed data...");

            User admin = new User();
            admin.setName("Admin User");
            admin.setUsername("admin");
            admin.setPasswordHash(passwordEncoder.encode("password"));
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);

            User manager = new User();
            manager.setName("Manager One");
            manager.setUsername("manager1");
            manager.setPasswordHash(passwordEncoder.encode("password"));
            manager.setRole(Role.MANAGER);
            userRepository.save(manager);

            User user1 = new User();
            user1.setName("User One");
            user1.setUsername("user1");
            user1.setPasswordHash(passwordEncoder.encode("password"));
            user1.setRole(Role.USER);
            userRepository.save(user1);

            User user2 = new User();
            user2.setName("User Two");
            user2.setUsername("user2");
            user2.setPasswordHash(passwordEncoder.encode("password"));
            user2.setRole(Role.USER);
            userRepository.save(user2);

            log.info("Database initialized with {} users", userRepository.count());
            log.info("Sample credentials - admin:password, manager1:password, user1:password, user2:password");
        }
    }
}
