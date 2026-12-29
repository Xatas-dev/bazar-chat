package org.bazar.chat.adapter.inbound.kafka;

import org.bazar.chat.adapter.inbound.kafka.dto.SpaceMembershipEventDto;
import org.bazar.chat.app.api.chat.dto.CreateChatReadStateDto;
import org.bazar.chat.app.api.chat.dto.DeleteChatReadStateDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ChatKafkaMapper {
    CreateChatReadStateDto mapToCreateChatReadStateDto(SpaceMembershipEventDto dto);

    DeleteChatReadStateDto mapToDeleteChatReadStateDto(SpaceMembershipEventDto dto);
}
