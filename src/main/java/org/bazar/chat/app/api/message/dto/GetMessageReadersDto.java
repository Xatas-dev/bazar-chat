package org.bazar.chat.app.api.message.dto;

public record GetMessageReadersDto(
        Long chatId,
        Long messageId
) {
}
