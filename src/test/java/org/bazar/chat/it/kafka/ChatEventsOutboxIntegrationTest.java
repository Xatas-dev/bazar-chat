package org.bazar.chat.it.kafka;

import com.fasterxml.jackson.databind.JsonNode;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.bazar.chat.TestDataTransformUtil;
import org.bazar.chat.adapter.outbound.outbox.MessageOutboxListener;
import org.bazar.chat.app.api.message.dto.event.MessageCreatedEvent;
import org.bazar.chat.domain.message.Message;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.IllegalTransactionStateException;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;

import static builder.ChatBuilder.DEFAULT_SPACE_ID;
import static builder.JwtBuilder.TEST_USER_ID;
import static org.awaitility.Awaitility.await;
import static org.bazar.chat.it.kafka.ChatEventsOutboxIntegrationTest.CHAT_EVENTS_TOPIC;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@EmbeddedKafka(partitions = 1, topics = {CHAT_EVENTS_TOPIC}, bootstrapServersProperty = "spring.kafka.bootstrap-servers")
@TestPropertySource(properties = "namastack.outbox.polling.fixed.interval=200ms")
public class ChatEventsOutboxIntegrationTest extends AbstractKafkaIntegrationTest {
    protected static final String CHAT_EVENTS_TOPIC = "bazar.chat.events";

    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;
    @Autowired
    private MessageOutboxListener messageOutboxListener;
    private Consumer<String, String> consumer;

    @BeforeEach
    void setUp() {
        wireMockTestHelper.startMockBazarPersonaServer();
        wireMockTestHelper.startMockBazarSpaceServer();
        wireMockTestHelper.stubBazarPersonaGetUsers_200(List.of(TEST_USER_ID), "/MessageControllerIntegrationTest/PersonaGetUsersResponse.json");
        wireMockTestHelper.stubBazarSpaceGetUsers_200(DEFAULT_SPACE_ID.toString(), "/MessageControllerIntegrationTest/SpaceGetUsersResponse.json");
        when(bazarAuthorizationClient.authorize(any())).thenReturn(true);
        consumer = getKafkaConsumer(embeddedKafka, CHAT_EVENTS_TOPIC);
    }

    @AfterEach
    void tearDown() {
        consumer.close();
    }

    @Test
    @DisplayName("Событие CREATED отправляется из outbox в bazar.chat.events с ключом messageId и удаляется из таблицы")
    void messageCreated_isRelayedToKafka() throws Exception {
        Long chatId = testDataHelper.createRealChat().id();
        testDataHelper.createRealMessage(chatId);
        Message message = messageJpaRepository.findAll().getFirst();

        ConsumerRecord<String, String> record =
                KafkaTestUtils.getSingleRecord(consumer, CHAT_EVENTS_TOPIC, Duration.ofSeconds(10));

        assertEquals(message.getId().toString(), record.key());
        JsonNode payload = TestDataTransformUtil.objectMapper.readTree(record.value());
        assertEquals("CREATED", payload.get("type").asText());
        assertEquals(message.getId().longValue(), payload.get("messageId").asLong());
        assertEquals(DEFAULT_SPACE_ID.longValue(), payload.get("spaceId").asLong());
        assertEquals(TEST_USER_ID.toString(), payload.get("author").get("id").asText());
        assertEquals("Jane Doe", payload.get("author").get("displayName").asText());
        assertEquals("https://storage.example.com/avatars/550e8400-e29b-41d4-a716-446655440000.jpg",
                payload.get("author").get("avatarUrl").asText());
        assertEquals("content", payload.get("content").asText());

        await()
                .atMost(Duration.ofSeconds(10))
                .pollInterval(Duration.ofMillis(200))
                .until(() -> testDataHelper.findOutboxRows().isEmpty());
    }

    @Test
    @DisplayName("Вне транзакции событие в outbox не пишется")
    void handleOutsideTransaction_isRejected() {
        MessageCreatedEvent event = new MessageCreatedEvent(
                3L, 2L, "content", Instant.now(), TEST_USER_ID, null, null, List.of(), Set.of(), 1L);

        assertThrows(IllegalTransactionStateException.class,
                () -> messageOutboxListener.handle(event));
    }
}
