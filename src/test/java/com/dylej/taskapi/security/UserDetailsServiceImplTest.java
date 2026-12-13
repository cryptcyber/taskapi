package com.dylej.taskapi.security;

import com.dylej.taskapi.entity.AppUser;
import com.dylej.taskapi.entity.Role;
import com.dylej.taskapi.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserDetailsServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserDetailsServiceImpl userDetailsService;

    @Test
    void mapsRoleEnumToSpringSecurityAuthority() {
        AppUser appUser = AppUser.builder()
                .username("admin")
                .password("encoded-password")
                .role(Role.ROLE_ADMIN)
                .build();
        when(userRepository.findByUsername("admin"))
                .thenReturn(Optional.of(appUser));

        UserDetails userDetails = userDetailsService.loadUserByUsername("admin");

        assertEquals(1, userDetails.getAuthorities().size());
        assertEquals("ROLE_ADMIN",
                userDetails.getAuthorities().iterator().next().getAuthority());
    }
}
