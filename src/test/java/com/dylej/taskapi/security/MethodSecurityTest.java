package com.dylej.taskapi.security;

import com.dylej.taskapi.entity.AppUser;
import com.dylej.taskapi.entity.Role;
import com.dylej.taskapi.entity.Task;
import com.dylej.taskapi.repository.TaskRepository;
import com.dylej.taskapi.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "jwt.secret=test-secret-key-that-is-at-least-32-bytes-long",
        "jwt.expiration=60000"
})
@AutoConfigureMockMvc
class MethodSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
        userRepository.deleteAll();
        userRepository.save(AppUser.builder()
                .username("test-user")
                .password("encoded-password")
                .role(Role.ROLE_USER)
                .build());
        AppUser otherUser = userRepository.save(AppUser.builder()
                .username("other-user")
                .password("encoded-password")
                .role(Role.ROLE_USER)
                .build());
        taskRepository.save(Task.builder()
                .title("Other user's task")
                .owner(otherUser)
                .build());
    }

    @Test
    void userCannotAccessAdminEndpoint() throws Exception {
        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", bearerToken("test-user")))
                .andExpect(status().isForbidden());

        Long taskId = taskRepository.findAllByOwner_Username("other-user")
                .getFirst().getId();
        mockMvc.perform(get("/api/admin/tasks/{id}", taskId)
                        .header("Authorization", bearerToken("test-user")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanAccessAdminEndpoint() throws Exception {
        userRepository.save(AppUser.builder()
                .username("test-admin")
                .password("encoded-password")
                .role(Role.ROLE_ADMIN)
                .build());

        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", bearerToken("test-admin")))
                .andExpect(status().isOk())
                .andExpect(content().string("Welcome to the Admin Dashboard!"));
    }

    @Test
    void userCanAccessTaskEndpoint() throws Exception {
        mockMvc.perform(get("/api/tasks")
                        .header("Authorization", bearerToken("test-user")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void taskCreationAssignsAuthenticatedUserAsOwner() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .header("Authorization", bearerToken("test-user"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"My task","description":"Mine"}
                                """))
                .andExpect(status().isCreated());

        org.junit.jupiter.api.Assertions.assertEquals(
                1, taskRepository.findAllByOwner_Username("test-user").size());
    }

    @Test
    void userCannotReadOrModifyAnotherUsersTask() throws Exception {
        Long taskId = taskRepository.findAllByOwner_Username("other-user")
                .getFirst().getId();
        String token = bearerToken("test-user");

        mockMvc.perform(get("/api/tasks/{id}", taskId)
                        .header("Authorization", token))
                .andExpect(status().isNotFound());
        mockMvc.perform(put("/api/tasks/{id}", taskId)
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Changed","description":"No","completed":true}
                                """))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/tasks/{id}", taskId)
                        .header("Authorization", token))
                .andExpect(status().isNotFound());
    }

    @Test
    void administratorCanOperateOnAnotherUsersTaskThroughTaskEndpoints() throws Exception {
        Long taskId = taskRepository.findAllByOwner_Username("other-user")
                .getFirst().getId();
        userRepository.save(AppUser.builder()
                .username("test-admin")
                .password("encoded-password")
                .role(Role.ROLE_ADMIN)
                .build());

        mockMvc.perform(get("/api/tasks")
                        .header("Authorization", bearerToken("test-admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/api/tasks/{id}", taskId)
                        .header("Authorization", bearerToken("test-admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Other user's task"));
        mockMvc.perform(put("/api/tasks/{id}", taskId)
                        .header("Authorization", bearerToken("test-admin"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Changed","description":"Updated","completed":true}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Changed"));
        mockMvc.perform(delete("/api/tasks/{id}", taskId)
                        .header("Authorization", bearerToken("test-admin")))
                .andExpect(status().isNoContent());
        org.junit.jupiter.api.Assertions.assertFalse(
                taskRepository.existsById(taskId));
    }

    @Test
    void administratorCreatesTaskUnderOwnAccount() throws Exception {
        userRepository.save(AppUser.builder()
                .username("test-admin")
                .password("encoded-password")
                .role(Role.ROLE_ADMIN)
                .build());

        mockMvc.perform(post("/api/tasks")
                        .header("Authorization", bearerToken("test-admin"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Admin task","description":"Owned by admin"}
                                """))
                .andExpect(status().isCreated());

        org.junit.jupiter.api.Assertions.assertEquals(
                1, taskRepository.findAllByOwner_Username("test-admin").size());
    }

    @Test
    void unauthenticatedRequestCannotAccessAdminEndpoint() throws Exception {
        mockMvc.perform(get("/api/admin/dashboard"))
                .andExpect(status().isUnauthorized());
    }

    private String bearerToken(String username) {
        return "Bearer " + jwtService.generateToken(username);
    }
}
