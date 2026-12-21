package com.koda.kodadesk.ticket.comments.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCommentRequest(
        @NotBlank(message = "comment content is required") @Size(max = 2000, message = "comment maksimal 2000 characters") String content,
        boolean isInternal) {

}
