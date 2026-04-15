package com.ClubCycle.ClubCycle.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ClubCycle.ClubCycle.entity.UserSessionEntity;

public interface UserSessionRepository extends JpaRepository<UserSessionEntity, UUID> {
    
    Optional<UserSessionEntity> findByRefreshToken(String refreshToken);
    
    Optional<UserSessionEntity> findByAccessToken(String accessToken);
    
    Optional<UserSessionEntity> findByUserIdAndIsRevokedFalse(UUID userId);
}
