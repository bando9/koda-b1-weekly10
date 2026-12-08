package com.koda.kodadesk.category.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCategoryRequest(
                @NotBlank(message = "name category is required") @Size(min = 3, max = 100) String name,
                @Size(min = 1, max = 500, message = "description maksimal 500 characters") String description) {

}
