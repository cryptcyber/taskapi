package com.dylej.taskapi.service;

import com.dylej.taskapi.entity.AppUser;
import com.dylej.taskapi.entity.Role;
import com.dylej.taskapi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
public class AdminInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String username;
    private final String password;

    public AdminInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${admin.initializer.username:admin}") String username,
            @Value("${admin.initializer.password:}") String password) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (username == null || username.isBlank()) {
            throw new IllegalStateException(
                    "admin.initializer.username must be configured");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "Set ADMIN_INITIAL_PASSWORD to provision the development administrator");
        }
        if (username.length() < 3 || username.length() > 50 || password.length() < 6) {
            throw new IllegalStateException(
                    "Admin username must be 3-50 characters and password at least 6 characters");
        }

        userRepository.findByUsername(username).ifPresentOrElse(user -> {
            if (user.getRole() != Role.ROLE_ADMIN) {
                throw new IllegalStateException(
                        "Development admin username belongs to a non-admin account");
            }
        }, () -> userRepository.save(AppUser.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .role(Role.ROLE_ADMIN)
                .build()));
    }
}
