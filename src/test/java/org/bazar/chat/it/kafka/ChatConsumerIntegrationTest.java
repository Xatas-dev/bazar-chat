package org.bazar.chat.it.kafka;

import builder.SpaceDeletingDtoBuilder;
import builder.SpaceMembershipEventDtoBuilder;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.producer.Producer;
import org.bazar.chat.domain.chat.Chat;
import org.bazar.chat.domain.chat.ChatReadState;
import org.bazar.chat.domain.message.Message;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;

import java.time.Duration;
import java.util.UUID;

import static org.awaitility.Awaitility.await;
import static org.bazar.chat.it.kafka.AbstractKafkaIntegrationTest.SPACE_DELETE_TOPIC;
import static org.bazar.chat.it.kafka.AbstractKafkaIntegrationTest.SPACE_MEMBERSHIP_EVENTS_TOPIC;
import static org.junit.jupiter.api.Assertions.assertEquals;

@EmbeddedKafka(partitions = 1, topics = {SPACE_DELETE_TOPIC, SPACE_MEMBERSHIP_EVENTS_TOPIC})
public class ChatConsumerIntegrationTest extends AbstractKafkaIntegrationTest {
    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;

    @Test
    @DisplayName("Успешно удаление чата через Kafka")
    void deleteChat_success() throws JsonProcessingException {
        Consumer<String, String> kafkaConsumer = getKafkaConsumer(embeddedKafka, SPACE_DELETE_TOPIC);
        Producer<String, String> kafkaProducer = getKafkaProducer(embeddedKafka);
        Chat chat = testDataHelper.createChatWith(SpaceDeletingDtoBuilder.SPACE_ID);
        testDataHelper.createMessageWith(chat, UUID.randomUUID());

        sendMessage(kafkaConsumer, kafkaProducer, SPACE_DELETE_TOPIC, "", SpaceDeletingDtoBuilder.buildDefault());

        await()
                .atMost(Duration.ofSeconds(10))
                .pollInterval(Duration.ofMillis(200))
                .until(() -> chatJpaRepository.findBySpaceId(SpaceDeletingDtoBuilder.SPACE_ID).isEmpty()
                        && messageJpaRepository.findAll().isEmpty());
    }

    @Test
    @DisplayName("Успешная обработка сообщения о добавлении нового пользователя в пространство")
    void membershipEvent_Added() throws JsonProcessingException {
        Long spaceId = 5L;
        UUID eventUserId = UUID.randomUUID();
        Consumer<String, String> kafkaConsumer = getKafkaConsumer(embeddedKafka, SPACE_DELETE_TOPIC);
        Producer<String, String> kafkaProducer = getKafkaProducer(embeddedKafka);
        Chat chat = testDataHelper.createChatWith(spaceId);
        testDataHelper.createMessageWith(chat, UUID.randomUUID());
        testDataHelper.createMessageWith(chat, UUID.randomUUID());
        Message lastMessage = testDataHelper.createMessageWith(chat, UUID.randomUUID());

        sendMessage(kafkaConsumer, kafkaProducer, SPACE_MEMBERSHIP_EVENTS_TOPIC, "", SpaceMembershipEventDtoBuilder.buildAdded(
                spaceId, eventUserId
        ));

        await()
                .atMost(Duration.ofSeconds(10))
                .pollInterval(Duration.ofMillis(200))
                .until(() -> {
                    chatReadStateJpaRepository.findByChatIdAndUserId(chat.getId(), eventUserId).orElseThrow();
                    return true;
                });
        ChatReadState chatReadState = chatReadStateJpaRepository.findByChatIdAndUserId(chat.getId(), eventUserId)
                .orElseThrow();
        assertEquals(lastMessage.getId(), chatReadState.getMessage().getId());
    }

    @Test
    @DisplayName("Успешная обработка сообщения о удалении пользователя из пространства")
    void membershipEvent_Removed() throws JsonProcessingException {
        Long spaceId = 5L;
        UUID eventUserId = UUID.randomUUID();
        Consumer<String, String> kafkaConsumer = getKafkaConsumer(embeddedKafka, SPACE_DELETE_TOPIC);
        Producer<String, String> kafkaProducer = getKafkaProducer(embeddedKafka);
        Chat chat = testDataHelper.createChatWith(spaceId);
        Message lastMessage = testDataHelper.createMessageWith(chat, UUID.randomUUID());
        testDataHelper.createChatReadStateWith(lastMessage, chat, eventUserId);

        sendMessage(kafkaConsumer, kafkaProducer, SPACE_MEMBERSHIP_EVENTS_TOPIC, "", SpaceMembershipEventDtoBuilder.buildRemoved(
                spaceId, eventUserId
        ));

        await()
                .atMost(Duration.ofSeconds(10))
                .pollInterval(Duration.ofMillis(200))
                .until(() -> chatReadStateJpaRepository.findByChatIdAndUserId(chat.getId(), eventUserId).isEmpty());
    }
}
