package com.dylej.taskapi.service;

import com.dylej.taskapi.entity.AppUser;
import com.dylej.taskapi.entity.Role;
import com.dylej.taskapi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminAccountProvisioner implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String username;
    private final String password;

    public AdminAccountProvisioner(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${admin.bootstrap.username:}") String username,
            @Value("${admin.bootstrap.password:}") String password) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        boolean hasUsername = username != null && !username.isBlank();
        boolean hasPassword = password != null && !password.isBlank();
        if (!hasUsername && !hasPassword) {
            return;
        }
        if (!hasUsername || !hasPassword) {
            throw new IllegalStateException(
                    "Both admin.bootstrap.username and admin.bootstrap.password must be configured");
        }
        if (username.length() < 3 || username.length() > 50 || password.length() < 6) {
            throw new IllegalStateException(
                    "Bootstrap admin username must be 3-50 characters and password at least 6 characters");
        }

        userRepository.findByUsername(username).ifPresentOrElse(user -> {
            if (user.getRole() != Role.ROLE_ADMIN) {
                throw new IllegalStateException(
                        "Bootstrap admin username belongs to a non-admin account");
            }
        }, () -> userRepository.save(AppUser.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .role(Role.ROLE_ADMIN)
                .build()));
    }
}
