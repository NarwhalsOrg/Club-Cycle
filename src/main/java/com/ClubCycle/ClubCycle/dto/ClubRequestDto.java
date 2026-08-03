package com.ClubCycle.ClubCycle.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ClubRequestDto is used for creating and updating clubs.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClubRequestDto {

    @NotBlank(message = "Club name is required")
    private String name;

    private String description;
}
