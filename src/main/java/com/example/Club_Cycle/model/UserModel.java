package com.example.Club_Cycle.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.UniqueElements;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import jakarta.validation.constraints.*;

import java.time.Instant;

@Document(collection = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserModel {

    @Id
    private String id;

    @NotBlank(message = "Name is required")
    @Size(min = 3, max = 50)
    private String name;


    @NotBlank(message = "UserName is required")
    @UniqueElements(message = "UserName Should ve Unique")
    @Size(min = 3, max = 50)
    @Indexed(unique = true)
    private String username;

    @NotBlank
    @Email(message = "Invalid email format")
    @Indexed(unique = true)
    private String email;


    @NotBlank
    private String password;
    private String refreshToken;
    private String designation;
    private String description;
    private String role;

    @CreatedDate
    private Instant createdAt;
    @LastModifiedDate
    private Instant updatedAt;

}
