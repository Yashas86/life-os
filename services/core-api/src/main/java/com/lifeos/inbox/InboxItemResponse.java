package com.lifeos.inbox;

import java.time.Instant;
import java.util.UUID;

public record InboxItemResponse(
        UUID id,
        String title,
        InboxSpace space,
        InboxSourceType sourceType,
        String rawContent,
        InboxStatus status,
        Instant createdAt,
        Instant updatedAt
) {
    public static InboxItemResponse from(InboxItem item) {
        return new InboxItemResponse(
                item.getId(),
                item.getTitle(),
                item.getSpace(),
                item.getSourceType(),
                item.getRawContent(),
                item.getStatus(),
                item.getCreatedAt(),
                item.getUpdatedAt()
        );
    }
}
