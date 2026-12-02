package org.bazar.chat.app.api.message.dto;

import java.util.List;

// TODO: перевести на output в рамках BZR-273
public record GetMessageReadersResultDto(
        List<AuthorDto> readers
) {
}
