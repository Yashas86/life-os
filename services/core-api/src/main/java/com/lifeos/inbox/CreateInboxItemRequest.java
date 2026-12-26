package com.lifeos.inbox;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateInboxItemRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 255, message = "Title must not exceed 255 characters")
        String title,

        InboxSpace space,

        @NotNull(message = "Source type is required")
        InboxSourceType sourceType,

        @NotBlank(message = "Content is required")
        @Size(max = 50000, message = "Content must not exceed 50000 characters")
        String rawContent
) {
}
