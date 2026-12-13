package com.dylej.taskapi.service;

import com.dylej.taskapi.entity.AppUser;
import com.dylej.taskapi.entity.Role;
import com.dylej.taskapi.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.ApplicationArguments;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminAccountProvisionerTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final ApplicationArguments arguments = mock(ApplicationArguments.class);

    @Test
    void provisionsConfiguredAdminWithEncodedPassword() {
        when(userRepository.findByUsername("bootstrap-admin"))
                .thenReturn(Optional.empty());
        when(passwordEncoder.encode("secure-password"))
                .thenReturn("encoded-password");
        AdminAccountProvisioner provisioner =
                new AdminAccountProvisioner(
                        userRepository, passwordEncoder,
                        "bootstrap-admin", "secure-password");

        provisioner.run(arguments);

        org.mockito.ArgumentCaptor<AppUser> userCaptor =
                org.mockito.ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(userCaptor.capture());
        assertEquals(Role.ROLE_ADMIN, userCaptor.getValue().getRole());
        assertEquals("encoded-password", userCaptor.getValue().getPassword());
    }

    @Test
    void refusesToPromoteAnExistingNonAdminAccount() {
        when(userRepository.findByUsername("existing-user"))
                .thenReturn(Optional.of(AppUser.builder()
                        .username("existing-user")
                        .role(Role.ROLE_USER)
                        .build()));
        AdminAccountProvisioner provisioner =
                new AdminAccountProvisioner(
                        userRepository, passwordEncoder,
                        "existing-user", "secure-password");

        assertThrows(IllegalStateException.class,
                () -> provisioner.run(arguments));
        verify(userRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void requiresBothBootstrapCredentials() {
        AdminAccountProvisioner provisioner =
                new AdminAccountProvisioner(
                        userRepository, passwordEncoder,
                        "bootstrap-admin", "");

        assertThrows(IllegalStateException.class,
                () -> provisioner.run(arguments));
    }
}
