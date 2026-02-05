package com.example.Club_Cycle.repository;

import com.example.Club_Cycle.model.UserModel;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@SuppressWarnings("unused")
@Repository
public interface UserRepository extends MongoRepository<UserModel, String> {

    Optional<UserModel> findByEmail(String email);
    Optional<UserModel> findByUsername(String username);

    boolean existsByEmail(String email);
    boolean existsByUsername(String username);

}
