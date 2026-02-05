package com.example.Club_Cycle.service;

import com.example.Club_Cycle.model.UserModel;

import java.util.List;
import java.util.Optional;

public interface UserService {

    UserModel createUser(UserModel user);

    Optional<UserModel> getUserById(String id);

    Optional<UserModel> getUserByEmail(String email);

    Optional<UserModel> getUserByUsername(String username);

    List<UserModel> getAllUsers();

    UserModel updateUser(String id, UserModel user);

    void deleteUser(String id);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);
}
