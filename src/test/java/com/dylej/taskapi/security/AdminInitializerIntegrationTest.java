package com.dylej.taskapi.security;

import com.dylej.taskapi.dto.LoginResponse;
import com.dylej.taskapi.entity.AppUser;
import com.dylej.taskapi.entity.Role;
import com.dylej.taskapi.entity.Task;
import com.dylej.taskapi.repository.TaskRepository;
import com.dylej.taskapi.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "jwt.secret=test-secret-key-that-is-at-least-32-bytes-long",
        "jwt.expiration=60000",
        "admin.initializer.username=dev-profile-initializer-admin",
        "admin.initializer.password=secure-password"
})
@ActiveProfiles("dev")
@AutoConfigureMockMvc
class AdminInitializerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void provisionsAdminAllowsLoginAndRestrictsAdministrativeActions() throws Exception {
        AppUser admin = userRepository.findByUsername("dev-profile-initializer-admin")
                .orElseThrow();
        assertEquals(Role.ROLE_ADMIN, admin.getRole());
        assertNotEquals("secure-password", admin.getPassword());
        org.junit.jupiter.api.Assertions.assertTrue(
                passwordEncoder.matches("secure-password", admin.getPassword()));

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"dev-profile-initializer-admin",
                                 "password":"secure-password"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();
        LoginResponse loginResponse = objectMapper.readValue(
                loginResult.getResponse().getContentAsString(), LoginResponse.class);
        assertNotNull(loginResponse.token());
        String adminToken = loginResponse.token();
        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", bearerToken(adminToken)))
                .andExpect(status().isOk())
                .andExpect(content().string("Welcome to the Admin Dashboard!"));

        AppUser owner = userRepository.save(AppUser.builder()
                .username("initializer-test-owner")
                .password(passwordEncoder.encode("owner-password"))
                .role(Role.ROLE_USER)
                .build());
        Task task = taskRepository.save(Task.builder()
                .title("Owned by regular user")
                .owner(owner)
                .build());

        mockMvc.perform(get("/api/admin/tasks/{id}", task.getId())
                        .header("Authorization", bearerToken(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Owned by regular user"));

        String ownerToken = jwtService.generateToken("initializer-test-owner");
        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", bearerToken(ownerToken)))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/tasks")
                        .header("Authorization",
                                bearerToken(jwtService.generateToken("removed-user"))))
                .andExpect(status().isUnauthorized());
    }

    private String bearerToken(String token) {
        return "Bearer " + token;
    }
}
