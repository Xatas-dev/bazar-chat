package org.bazar.chat.app.api.chat.dto;

import java.util.UUID;

public record DeleteChatReadStateDto(
        Long spaceId,
        UUID userId
) {
}
