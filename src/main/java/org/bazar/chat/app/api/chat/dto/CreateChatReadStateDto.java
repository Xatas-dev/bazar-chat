package org.bazar.chat.app.api.chat.dto;

import java.util.UUID;

public record CreateChatReadStateDto(
        Long spaceId,
        UUID userId
) {
}
