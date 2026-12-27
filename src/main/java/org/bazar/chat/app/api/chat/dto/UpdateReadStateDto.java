package org.bazar.chat.app.api.chat.dto;

public record UpdateReadStateDto(
    Long chatId,
    Long lastReadMessageId
) {}
