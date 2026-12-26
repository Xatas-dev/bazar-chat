package org.bazar.chat.adapter.outbound.outbox;

import io.namastack.outbox.Outbox;
import io.namastack.outbox.handler.OutboxRecordMetadata;
import io.namastack.outbox.kafka.KafkaOutboxRouting;
import org.bazar.chat.adapter.outbound.outbox.dto.OutboxMessageEventDto;
import org.bazar.chat.app.api.message.dto.AuthorDto;
import org.bazar.chat.app.api.message.dto.AuthorStatus;
import org.bazar.chat.app.api.message.dto.event.MessageCreatedEvent;
import org.bazar.chat.fw.OutboxKafkaRoutingConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class MessageOutboxListenerTest {
    private static final UUID AUTHOR_ID = UUID.fromString("0b9d8a4e-3c1f-4d2a-9e7b-1a2b3c4d5e6f");
    private static final String AVATAR_URL = "https://storage.example.com/avatars/alice.jpg";
    private static final String TOPIC = "bazar.chat.events";

    private final Outbox outbox = mock(Outbox.class);
    private final ObjectMapper objectMapper = JsonMapper.builder().build();
    private final KafkaOutboxRouting routing = new OutboxKafkaRoutingConfig().kafkaOutboxRouting(TOPIC, objectMapper);
    private final MessageOutboxListener listener =
            new MessageOutboxListener(outbox, Mappers.getMapper(OutboxMessageMapper.class));

    @Test
    @DisplayName("Событие CREATED пишется в outbox и отправляется в bazar.chat.events с ключом messageId")
    void handleCreated() {
        Object payload = handleAndCapture(new AuthorDto(AUTHOR_ID, "Alice", AVATAR_URL, AuthorStatus.EXIST));
        OutboxRecordMetadata metadata = new OutboxRecordMetadata("30", "handler", Instant.now(), Map.of(), 0, "record-id", "default");

        assertTrue(routing.shouldExternalize(payload, metadata));
        assertEquals(TOPIC, routing.resolveTopic(payload, metadata));
        assertEquals("30", routing.extractKey(payload, metadata));

        String kafkaValue = (String) routing.mapPayload(payload, metadata);
        JsonNode json = objectMapper.readTree(kafkaValue);
        assertEquals(7, json.size());
        assertEquals("CREATED", json.get("type").asString());
        assertEquals(10L, json.get("spaceId").asLong());
        assertEquals(20L, json.get("chatId").asLong());
        assertEquals(30L, json.get("messageId").asLong());
        assertEquals(AUTHOR_ID.toString(), json.get("author").get("id").asString());
        assertEquals("Alice", json.get("author").get("displayName").asString());
        assertEquals(AVATAR_URL, json.get("author").get("avatarUrl").asString());
        assertEquals("Hello", json.get("content").asString());
        assertEquals("2026-12-21T10:15:30Z", json.get("createdAt").asString());

        // Namastack читает строку outbox обратно в класс из record_type
        assertEquals(payload, objectMapper.readValue(kafkaValue, OutboxMessageEventDto.Created.class));
    }

    @Test
    @DisplayName("Неизвестный автор: id есть, displayName и avatarUrl = null")
    void handleCreated_unknownAuthor() {
        JsonNode json = objectMapper.readTree(objectMapper.writeValueAsString(handleAndCapture(null)));

        assertEquals(AUTHOR_ID.toString(), json.get("author").get("id").asString());
        assertTrue(json.get("author").get("displayName").isNull());
        assertTrue(json.get("author").get("avatarUrl").isNull());
    }

    private Object handleAndCapture(AuthorDto author) {
        listener.handle(new MessageCreatedEvent(
                30L, 20L, "Hello", Instant.parse("2026-12-21T10:15:30Z"), AUTHOR_ID, author, null, List.of(), Set.of(), 10L));

        ArgumentCaptor<Object> payload = ArgumentCaptor.forClass(Object.class);
        verify(outbox).schedule(payload.capture(), eq("30"));
        return payload.getValue();
    }
}
