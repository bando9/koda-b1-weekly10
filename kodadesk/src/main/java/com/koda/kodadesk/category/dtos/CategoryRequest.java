package com.koda.kodadesk.category.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
                @NotNull(message = "Support team ID is required") Long supportTeamId,

                @NotBlank(message = "Category code is required") @Size(max = 30) String code,

                @NotBlank(message = "Category name is required") @Size(max = 100) String name,

                String description) {

}
