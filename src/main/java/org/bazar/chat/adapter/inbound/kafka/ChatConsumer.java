package org.bazar.chat.adapter.inbound.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bazar.chat.adapter.inbound.kafka.dto.SpaceDeletingDto;
import org.bazar.chat.adapter.inbound.kafka.dto.SpaceMembershipEventDto;
import org.bazar.chat.app.api.chat.CreateChatReadStateForNewUserInbound;
import org.bazar.chat.app.api.chat.DeleteChatBySpaceIdInbound;
import org.bazar.chat.app.api.chat.DeleteChatReadStateForRemovedUserInbound;
import org.bazar.chat.app.api.chat.dto.CreateChatReadStateDto;
import org.bazar.chat.app.api.chat.dto.DeleteChatReadStateDto;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import static org.bazar.chat.adapter.inbound.kafka.dto.SpaceMembershipEventType.Added;
import static org.bazar.chat.adapter.inbound.kafka.dto.SpaceMembershipEventType.Removed;

/**
 * Слушатель топика по удалению пространства
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ChatConsumer {
    private final ObjectMapper mapper;
    private final DeleteChatBySpaceIdInbound deleteChatBySpaceIdInbound;
    private final ChatKafkaMapper chatKafkaMapper;
    private final CreateChatReadStateForNewUserInbound createChatReadStateForNewUserInbound;
    private final DeleteChatReadStateForRemovedUserInbound deleteChatReadStateForRemovedUserInbound;

    @KafkaListener(topics = "${kafka.space-delete.topic}")
    public void spaceDelete(String message) {
        log.info("Received message: {} in [space.events.delete] topic", message);
        SpaceDeletingDto dto = mapper.readValue(message, SpaceDeletingDto.class);
        deleteChatBySpaceIdInbound.execute(dto.spaceId());
    }

    @KafkaListener(topics = "${kafka.space-membership-events.topic}")
    public void membershipEvent(String message) {
        log.info("Received message: {} in [space.membership.events] topic", message);
        SpaceMembershipEventDto dto = mapper.readValue(message, SpaceMembershipEventDto.class);
        if (Added.equals(dto.type())) {
            CreateChatReadStateDto createChatReadStateDto = chatKafkaMapper.mapToCreateChatReadStateDto(dto);
            createChatReadStateForNewUserInbound.execute(createChatReadStateDto);
            return;
        }
        if (Removed.equals(dto.type())) {
            DeleteChatReadStateDto deleteChatReadStateDto = chatKafkaMapper.mapToDeleteChatReadStateDto(dto);
            deleteChatReadStateForRemovedUserInbound.execute(deleteChatReadStateDto);
            return;
        }
        log.info("Unknown type in [space.membership.events]: {}", dto.type());
    }
}
