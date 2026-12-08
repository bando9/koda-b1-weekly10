package com.koda.kodadesk.category.dtos;

import java.time.LocalDateTime;

import com.koda.kodadesk.category.models.Category;

public record CategoryResponse(
        long id,
        String name,
        String description,
        LocalDateTime createdAt) {
    public static CategoryResponse from(Category category) {
        return new CategoryResponse(category.id(), category.name(), category.description(), category.CreatedAt());
    }

}
