package org.bazar.chat.adapter.outbound.outbox.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import java.time.Instant;
import java.util.UUID;

/**
 * Payload событий сообщения в топике bazar.chat.events (ключ - messageId). Вид события - в поле type.
 * <p>
 * Полное имя класса хранится в outbox_record.record_type: при переименовании или переносе класса
 * неотправленные строки не прочитаются.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes(@JsonSubTypes.Type(value = OutboxMessageEventDto.Created.class, name = "CREATED"))
public sealed interface OutboxMessageEventDto {
    /**
     * @param spaceId     Идентификатор пространства
     * @param chatId      Идентификатор чата
     * @param messageId   Идентификатор сообщения
     * @param author      Автор сообщения
     * @param content Текст сообщения, не длиннее 512 символов
     * @param createdAt   Дата и время создания сообщения
     */
    record Created(
            Long spaceId,
            Long chatId,
            Long messageId,
            Author author,
            String content,
            Instant createdAt
    ) implements OutboxMessageEventDto {
    }

    /**
     * @param id          Идентификатор автора
     * @param displayName Отображаемое имя автора, null если автор не найден
     * @param avatarUrl   URL аватарки автора, null если автор не найден или аватарки нет
     */
    record Author(UUID id, String displayName, String avatarUrl) {
    }
}
