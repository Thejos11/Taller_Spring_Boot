package com.taskflow.api.dto;

import com.taskflow.api.model.Category;

public record CategoryResponseDTO(
    Long id,
    String name,
    String description
) {
    public static CategoryResponseDTO fromEntity(Category category) {
        return new CategoryResponseDTO(
            category.getId(),
            category.getName(),
            category.getDescription()
        );
    }
}
