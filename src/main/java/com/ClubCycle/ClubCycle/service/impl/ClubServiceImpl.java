package com.ClubCycle.ClubCycle.service.impl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ClubCycle.ClubCycle.dto.ClubRequestDto;
import com.ClubCycle.ClubCycle.dto.ClubResponseDto;
import com.ClubCycle.ClubCycle.dto.UserResponseDto;
import com.ClubCycle.ClubCycle.entity.Club;
import com.ClubCycle.ClubCycle.entity.UserEntity;
import com.ClubCycle.ClubCycle.exception.BadRequestException;
import com.ClubCycle.ClubCycle.exception.ConflictException;
import com.ClubCycle.ClubCycle.exception.ResourceNotFoundException;
import com.ClubCycle.ClubCycle.mapper.ClubMapper;
import com.ClubCycle.ClubCycle.mapper.UserMapper;
import com.ClubCycle.ClubCycle.repository.ClubRepository;
import com.ClubCycle.ClubCycle.repository.UserRepositry;
import com.ClubCycle.ClubCycle.service.ClubService;
import com.ClubCycle.ClubCycle.util.LoggerUtil;


@Service
public class ClubServiceImpl implements ClubService {

    private static final Logger logger = LoggerFactory.getLogger(ClubServiceImpl.class);

    private final ClubRepository clubRepository;
    private final UserRepositry userRepository;
    private final ClubMapper clubMapper;
    private final UserMapper userMapper;

    public ClubServiceImpl(ClubRepository clubRepository, UserRepositry userRepository,
                           ClubMapper clubMapper, UserMapper userMapper) {
        this.clubRepository = clubRepository;
        this.userRepository = userRepository;
        this.clubMapper = clubMapper;
        this.userMapper = userMapper;
    }

    @Override
    @Transactional
    public ClubResponseDto createClub(ClubRequestDto clubRequestDto) {
        LoggerUtil.logDataFlow(logger, "CREATE CLUB", clubRequestDto.toString());

        if (clubRepository.existsByName(clubRequestDto.getName())) {
            throw new ConflictException("Club already exists with name: " + clubRequestDto.getName());
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getName())) {
            throw new BadRequestException("Authentication is required to create a club");
        }
        String username = authentication.getName();
        UserEntity creator = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", username));

        Club club = clubMapper.toEntity(clubRequestDto);
        club.setCreatedBy(creator);
        // Automatically add creator as the first member
        club.getMembers().add(creator);

        Club savedClub = clubRepository.save(club);
        return clubMapper.toResponseDto(savedClub);
    }

    @Override
    @Transactional
    public Optional<ClubResponseDto> updateClub(UUID id, ClubRequestDto clubRequestDto) {
        LoggerUtil.logDataFlow(logger, "UPDATE CLUB", "ID: " + id + ", DTO: " + clubRequestDto);

        return clubRepository.findById(id).map(existingClub -> {
            if (!existingClub.getName().equals(clubRequestDto.getName()) &&
                clubRepository.existsByName(clubRequestDto.getName())) {
                throw new ConflictException("Club already exists with name: " + clubRequestDto.getName());
            }

            clubMapper.updateEntityFromDto(clubRequestDto, existingClub);
            Club updatedClub = clubRepository.save(existingClub);
            return clubMapper.toResponseDto(updatedClub);
        });
    }

    @Override
    @Transactional
    public boolean deleteClub(UUID id) {
        LoggerUtil.logDataFlow(logger, "DELETE CLUB", "ID: " + id);
        if (clubRepository.existsById(id)) {
            clubRepository.deleteById(id);
            return true;
        }
        return false;
    }

    @Override
    public Optional<ClubResponseDto> getClubById(UUID id) {
        return clubRepository.findById(id).map(clubMapper::toResponseDto);
    }

    @Override
    public List<ClubResponseDto> getAllClubs() {
        return clubRepository.findAll().stream()
                .map(clubMapper::toResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void addMemberToClub(UUID clubId, UUID userId) {
        LoggerUtil.logDataFlow(logger, "ADD MEMBER", "ClubID: " + clubId + ", UserID: " + userId);

        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new ResourceNotFoundException("Club", clubId));

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        boolean alreadyMember = club.getMembers().stream()
                .anyMatch(member -> member.getId() != null && member.getId().equals(userId));
        if (alreadyMember) {
            throw new ConflictException("User is already a member of this club");
        }

        club.getMembers().add(user);
        clubRepository.save(club);
    }

    @Override
    @Transactional
    public void removeMemberFromClub(UUID clubId, UUID userId) {
        LoggerUtil.logDataFlow(logger, "REMOVE MEMBER", "ClubID: " + clubId + ", UserID: " + userId);

        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new ResourceNotFoundException("Club", clubId));

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        if (!club.getMembers().contains(user)) {
            throw new BadRequestException("User is not a member of this club");
        }

        club.getMembers().remove(user);
        clubRepository.save(club);
    }

    @Override
    public List<UserResponseDto> getClubMembers(UUID clubId) {
        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new ResourceNotFoundException("Club", clubId));

        return club.getMembers().stream()
                .map(userMapper::toResponseDto)
                .collect(Collectors.toList());
    }
}
