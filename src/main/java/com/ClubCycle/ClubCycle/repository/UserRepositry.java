package com.ClubCycle.ClubCycle.repository;

import java.util.Optional;
// Java imports
import java.util.UUID;

// Spring Data JPA imports
import org.springframework.data.jpa.repository.JpaRepository;

// Entity class import
import com.ClubCycle.ClubCycle.entity.UserEntity;



/**
 * UserRepositry is a Spring Data JPA repository interface for managing UserEntity instances. 
 * It extends JpaRepository, providing CRUD operations and additional query methods for UserEntity objects.
 * The repository uses UUID as the primary key type for UserEntity.
 * 
 * @author Vibhusahu
 * @version 1.0
 * @since 2029-03-29
 */
public interface UserRepositry extends JpaRepository<UserEntity, UUID> {
    Optional<UserEntity> findByEmail(String email);
    Optional<UserEntity> findByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
}
