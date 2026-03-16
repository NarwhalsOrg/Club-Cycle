package com.example.Club_Cycle.service.impl;

import com.example.Club_Cycle.exception.DuplicateResourceException;
import com.example.Club_Cycle.exception.ResourceNotFoundException;
import com.example.Club_Cycle.model.UserModel;
import com.example.Club_Cycle.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void createUserHashesPasswordBeforeSaving() {
        UserModel user = baseUser().build();
        when(passwordEncoder.encode("plain-password")).thenReturn("hashed-password");
        when(userRepository.save(any(UserModel.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserModel saved = userService.createUser(user);

        assertThat(saved.getPassword()).isEqualTo("hashed-password");
        verify(passwordEncoder).encode("plain-password");
        verify(userRepository).save(user);
    }

    @Test
    void createUserRejectsDuplicateEmail() {
        UserModel existing = baseUser().id("existing-id").build();
        when(userRepository.findByEmail("alex@example.com")).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> userService.createUser(baseUser().build()))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessage("Email already exists");

        verify(userRepository, never()).save(any(UserModel.class));
    }

    @Test
    void updateUserUpdatesCoreFieldsAndPassword() {
        UserModel existing = baseUser()
                .id("user-1")
                .password("old-hash")
                .build();
        UserModel update = UserModel.builder()
                .name("Updated Alex")
                .username("updated-alex")
                .email("updated@example.com")
                .password("new-password")
                .designation("Captain")
                .description("Updated")
                .role("ADMIN")
                .build();

        when(userRepository.findById("user-1")).thenReturn(Optional.of(existing));
        when(passwordEncoder.encode("new-password")).thenReturn("new-hash");
        when(userRepository.save(any(UserModel.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserModel saved = userService.updateUser("user-1", update, true);

        assertThat(saved.getName()).isEqualTo("Updated Alex");
        assertThat(saved.getUsername()).isEqualTo("updated-alex");
        assertThat(saved.getEmail()).isEqualTo("updated@example.com");
        assertThat(saved.getPassword()).isEqualTo("new-hash");
        verify(passwordEncoder).encode("new-password");
    }

    @Test
    void updateUserThrowsWhenMissing() {
        when(userRepository.findById("missing-id")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.updateUser("missing-id", baseUser().build(), false))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("User not found with id: missing-id");
    }

    private UserModel.UserModelBuilder baseUser() {
        return UserModel.builder()
                .name("Alex")
                .username("alex-user")
                .email("alex@example.com")
                .password("plain-password")
                .designation("Member")
                .description("Initial")
                .role("USER");
    }
}
