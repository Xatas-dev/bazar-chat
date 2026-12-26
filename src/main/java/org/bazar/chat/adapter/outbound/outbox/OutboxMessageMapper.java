package org.bazar.chat.adapter.outbound.outbox;

import org.bazar.chat.adapter.outbound.outbox.dto.OutboxMessageEventDto;
import org.bazar.chat.app.api.message.dto.event.MessageCreatedEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper
public interface OutboxMessageMapper {
    int TEXT_PREVIEW_MAX_LENGTH = 512;

    @Mapping(target = "messageId", source = "id")
    @Mapping(target = "author", source = "event")
    @Mapping(target = "content", source = "content", qualifiedByName = "mapToTextPreview")
    OutboxMessageEventDto.Created map(MessageCreatedEvent event);

    @Mapping(target = "id", source = "authorId")
    @Mapping(target = "displayName", source = "author.displayName")
    @Mapping(target = "avatarUrl", source = "author.avatarUrl")
    OutboxMessageEventDto.Author mapToAuthor(MessageCreatedEvent event);

    /**
     * Длина считается в символах Unicode, чтобы не разрезать эмодзи пополам
     */
    @Named("mapToTextPreview")
    default String mapToTextPreview(String content) {
        if (content == null || content.codePointCount(0, content.length()) <= TEXT_PREVIEW_MAX_LENGTH) {
            return content;
        }
        return content.substring(0, content.offsetByCodePoints(0, TEXT_PREVIEW_MAX_LENGTH));
    }
}
