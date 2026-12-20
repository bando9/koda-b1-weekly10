package com.koda.kodadesk.category.dtos;

import java.time.Instant;

import com.koda.kodadesk.category.models.Category;

public record CategoryResponse(
        long id,
        String name,
        String description,
        Instant createdAt) {
    public static CategoryResponse from(Category category) {
        return new CategoryResponse(category.getId(), category.getName(), category.getDescription(),
                category.getCreatedAt());
    }

}
