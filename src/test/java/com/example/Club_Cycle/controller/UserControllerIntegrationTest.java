package com.example.Club_Cycle.controller;

import com.example.Club_Cycle.TestcontainersConfiguration;
import com.example.Club_Cycle.dto.CreateUserRequest;
import com.example.Club_Cycle.dto.UpdateUserRequest;
import com.example.Club_Cycle.model.UserModel;
import com.example.Club_Cycle.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    void createUserReturnsSafeResponseAndPersistsHashedPassword() throws Exception {
        CreateUserRequest request = new CreateUserRequest(
                "Alex Rider",
                "alex-rider",
                "alex.rider@example.com",
                "secure-pass",
                "Lead",
                "Cycle captain",
                "ADMIN"
        );

        mockMvc.perform(post("/api/user/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.email", is("alex.rider@example.com")))
                .andExpect(jsonPath("$.password").doesNotExist());

        UserModel saved = userRepository.findByEmail("alex.rider@example.com").orElseThrow();
        org.assertj.core.api.Assertions.assertThat(passwordEncoder.matches("secure-pass", saved.getPassword())).isTrue();
    }

    @Test
    void updateUserUsesPathIdAndReturnsUpdatedBody() throws Exception {
        UserModel existing = userRepository.save(UserModel.builder()
                .name("Alex Rider")
                .username("alex-rider")
                .email("alex.rider@example.com")
                .password(passwordEncoder.encode("secure-pass"))
                .designation("Lead")
                .description("Cycle captain")
                .role("ADMIN")
                .build());

        UpdateUserRequest request = new UpdateUserRequest(
                "Alex Updated",
                "alex-updated",
                "alex.updated@example.com",
                "new-secure-pass",
                "President",
                "Updated description",
                "SUPER_ADMIN"
        );

        mockMvc.perform(put("/api/user/{id}", existing.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(existing.getId())))
                .andExpect(jsonPath("$.name", is("Alex Updated")))
                .andExpect(jsonPath("$.username", is("alex-updated")))
                .andExpect(jsonPath("$.email", is("alex.updated@example.com")))
                .andExpect(jsonPath("$.password").doesNotExist());

        UserModel updated = userRepository.findById(existing.getId()).orElseThrow();
        org.assertj.core.api.Assertions.assertThat(passwordEncoder.matches("new-secure-pass", updated.getPassword())).isTrue();
    }

    @Test
    void deleteUserReturnsNoContent() throws Exception {
        UserModel existing = userRepository.save(UserModel.builder()
                .name("Delete Me")
                .username("delete-me")
                .email("delete.me@example.com")
                .password(passwordEncoder.encode("secure-pass"))
                .designation("Member")
                .description("To delete")
                .role("USER")
                .build());

        mockMvc.perform(delete("/api/user/{id}", existing.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/user/{id}", existing.getId()))
                .andExpect(status().isNotFound());
    }
}
