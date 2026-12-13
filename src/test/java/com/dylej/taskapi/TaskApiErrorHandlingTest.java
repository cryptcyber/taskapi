package com.dylej.taskapi;

import com.dylej.taskapi.entity.AppUser;
import com.dylej.taskapi.entity.Role;
import com.dylej.taskapi.repository.TaskRepository;
import com.dylej.taskapi.repository.UserRepository;
import com.dylej.taskapi.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "jwt.secret=test-secret-key-that-is-at-least-32-bytes-long",
        "jwt.expiration=60000"
})
@AutoConfigureMockMvc
class TaskApiErrorHandlingTest {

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
    }

    @Test
    void createTaskRejectsBlankTitleWithValidationDetails() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"  ","description":"Description"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors").value(containsInAnyOrder(
                        "title: Title is required",
                        "title: Title must be between 3 and 100 characters")))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void getTaskReturnsMeaningfulNotFoundResponse() throws Exception {
        mockMvc.perform(get("/api/tasks/999")
                        .header("Authorization", bearerToken()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Task not found with id: 999"));
    }

    @Test
    void duplicateUsernameReturnsConflictResponse() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"test-user","password":"password123"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Username already exists"));
    }

    private String bearerToken() {
        return "Bearer " + jwtService.generateToken("test-user");
    }
}
