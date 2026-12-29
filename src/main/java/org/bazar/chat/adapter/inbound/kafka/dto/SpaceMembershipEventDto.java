package org.bazar.chat.adapter.inbound.kafka.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * Сообщение из топика по событиям пользователей в пространстве
 *
 * @param type Тип сообщения
 * @param spaceId Идентификатор пространства
 * @param userId Пользователь, относительно которого сделано действие
 * @param updatedAt Время события
 * @param addedByUserId Пользователь, который добавил другого в пространство
 * @param removedByUserId Пользователь, который удалил другого из пространства
 */
public record SpaceMembershipEventDto(
        SpaceMembershipEventType type,
        Long spaceId,
        UUID userId,
        Instant updatedAt,
        UUID addedByUserId,
        UUID removedByUserId
) {
}
