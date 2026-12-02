package org.bazar.chat.app.impl.service.message;

import lombok.RequiredArgsConstructor;
import org.bazar.chat.domain.message.Message;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

@Component
@RequiredArgsConstructor
public class MessageUserIdsCollector {
    public List<UUID> getUserIdsOf(Message message) {
        return Stream.concat(
                Stream.ofNullable(message.getUserId()),
                Stream.ofNullable(message.getReplyMessage()).map(Message::getUserId)
        ).toList();
    }
}
