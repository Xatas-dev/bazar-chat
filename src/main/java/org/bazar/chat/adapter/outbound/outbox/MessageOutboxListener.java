package org.bazar.chat.adapter.outbound.outbox;

import io.namastack.outbox.Outbox;
import lombok.RequiredArgsConstructor;
import org.bazar.chat.app.api.message.dto.event.MessageCreatedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Слушатель по записи событий в outbox, откуда они отправляются в Kafka.
 * <p>
 * В отличие от остальных слушателей - без {@code @Async}: запись должна попасть в ту же транзакцию, что и сообщение.
 */
@Component
@RequiredArgsConstructor
public class MessageOutboxListener {
    private final Outbox outbox;
    private final OutboxMessageMapper mapper;

    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    public void handle(MessageCreatedEvent event) {
        outbox.schedule(mapper.map(event), event.id().toString());
    }
}
