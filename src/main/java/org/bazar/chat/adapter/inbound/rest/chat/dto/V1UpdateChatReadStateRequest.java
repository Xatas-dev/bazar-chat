package org.bazar.chat.adapter.inbound.rest.chat.dto;

public record V1UpdateChatReadStateRequest(
        String lastReadMessageId
) {
}
