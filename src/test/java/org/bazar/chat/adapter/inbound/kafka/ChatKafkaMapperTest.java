package org.bazar.chat.adapter.inbound.kafka;

import org.bazar.chat.AbstractTest;
import org.bazar.chat.adapter.inbound.kafka.dto.SpaceMembershipEventDto;
import org.bazar.chat.app.api.chat.dto.CreateChatReadStateDto;
import org.bazar.chat.app.api.chat.dto.DeleteChatReadStateDto;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.bazar.chat.TestDataTransformUtil.readObjectFromFile;

public class ChatKafkaMapperTest extends AbstractTest {
    private final ChatKafkaMapper chatKafkaMapper = Mappers.getMapper(ChatKafkaMapper.class);

    @Test
    void mapToCreateChatReadStateDto() {
        SpaceMembershipEventDto getChatDto = readObjectFromFile(
                "/ChatKafkaMapperTest/SpaceMembershipEventDto.json", SpaceMembershipEventDto.class);

        CreateChatReadStateDto result = chatKafkaMapper.mapToCreateChatReadStateDto(getChatDto);

        assertEqualsToFile(result, "/ChatKafkaMapperTest/CreateChatReadStateDto.json");
    }

    @Test
    void mapToDeleteChatReadStateDto() {
        SpaceMembershipEventDto getChatDto = readObjectFromFile(
                "/ChatKafkaMapperTest/SpaceMembershipEventDto.json", SpaceMembershipEventDto.class);

        DeleteChatReadStateDto result = chatKafkaMapper.mapToDeleteChatReadStateDto(getChatDto);

        assertEqualsToFile(result, "/ChatKafkaMapperTest/DeleteChatReadStateDto.json");
    }
}
