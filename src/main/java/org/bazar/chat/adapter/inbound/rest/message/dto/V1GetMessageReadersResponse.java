package org.bazar.chat.adapter.inbound.rest.message.dto;

import java.util.List;
import java.util.UUID;

public record V1GetMessageReadersResponse(
    List<V1MessageReaderResponse> readers
) {
    public record V1MessageReaderResponse(
            UUID userId,
            String displayName,
            String avatarUrl,
            String status
    ) {}
}
