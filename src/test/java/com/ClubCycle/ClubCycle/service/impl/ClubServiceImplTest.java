package com.ClubCycle.ClubCycle.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import com.ClubCycle.ClubCycle.dto.ClubRequestDto;
import com.ClubCycle.ClubCycle.dto.ClubResponseDto;
import com.ClubCycle.ClubCycle.entity.Club;
import com.ClubCycle.ClubCycle.entity.UserEntity;
import com.ClubCycle.ClubCycle.exception.ConflictException;
import com.ClubCycle.ClubCycle.exception.ResourceNotFoundException;
import com.ClubCycle.ClubCycle.mapper.ClubMapper;
import com.ClubCycle.ClubCycle.mapper.UserMapper;
import com.ClubCycle.ClubCycle.repository.ClubRepository;
import com.ClubCycle.ClubCycle.repository.UserRepositry;

@ExtendWith(MockitoExtension.class)
public class ClubServiceImplTest {

    @Mock
    private ClubRepository clubRepository;

    @Mock
    private UserRepositry userRepository;

    @Mock
    private ClubMapper clubMapper;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private ClubServiceImpl clubService;

    private ClubRequestDto requestDto;
    private Club club;
    private UserEntity user;
    private ClubResponseDto responseDto;

    @BeforeEach
    void setUp() {
        requestDto = ClubRequestDto.builder()
                .name("Coding Club")
                .description("A club for coders")
                .build();

        user = new UserEntity();
        user.setId(UUID.randomUUID());
        user.setUsername("testuser");

        club = new Club();
        club.setId(UUID.randomUUID());
        club.setName("Coding Club");
        club.setMembers(new HashSet<>());

        responseDto = new ClubResponseDto(
                club.getId(),
                "Coding Club",
                "A club for coders",
                null,
                null,
                null
        );
    }

    @Test
    void createClub_Success() {
        // Mock SecurityContext
        Authentication auth = mock(Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getName()).thenReturn("testuser");
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(securityContext);

        when(clubRepository.existsByName(any())).thenReturn(false);
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(clubMapper.toEntity(any())).thenReturn(club);
        when(clubRepository.save(any())).thenReturn(club);
        when(clubMapper.toResponseDto(any())).thenReturn(responseDto);

        ClubResponseDto result = clubService.createClub(requestDto);

        assertNotNull(result);
        assertEquals(requestDto.getName(), result.name());
        verify(clubRepository).save(any());
        assertTrue(club.getMembers().contains(user));
        SecurityContextHolder.clearContext();
    }

    @Test
    void createClub_DuplicateName_ThrowsConflictException() {
        when(clubRepository.existsByName(any())).thenReturn(true);

        assertThrows(ConflictException.class, () -> clubService.createClub(requestDto));
    }

    @Test
    void getClubById_NotFound_ReturnsEmpty() {
        UUID id = UUID.randomUUID();
        when(clubRepository.findById(id)).thenReturn(Optional.empty());

        Optional<ClubResponseDto> result = clubService.getClubById(id);

        assertTrue(result.isEmpty());
    }

    @Test
    void addMemberToClub_Success() {
        UUID clubId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UserEntity newUser = new UserEntity();
        newUser.setId(userId);

        when(clubRepository.findById(clubId)).thenReturn(Optional.of(club));
        when(userRepository.findById(userId)).thenReturn(Optional.of(newUser));

        clubService.addMemberToClub(clubId, userId);

        assertTrue(club.getMembers().contains(newUser));
        verify(clubRepository).save(club);
    }
}
