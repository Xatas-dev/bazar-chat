package org.bazar.chat.fw;

import io.namastack.outbox.kafka.KafkaOutboxRouting;
import io.namastack.outbox.routing.selector.OutboxPayloadSelector;
import org.bazar.chat.adapter.outbound.outbox.dto.OutboxMessageEventDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.ObjectMapper;

@Configuration
public class OutboxKafkaRoutingConfig {
    @Bean
    public KafkaOutboxRouting kafkaOutboxRouting(@Value("${kafka.chat-events.topic}") String chatEventsTopic,
                                                 ObjectMapper objectMapper) {
        return KafkaOutboxRouting.builder()
                .route(OutboxPayloadSelector.type(OutboxMessageEventDto.class), route -> {
                    route.target(chatEventsTopic);
                    route.key((payload, metadata) -> metadata.getKey());
                    route.mapping((payload, metadata) -> objectMapper.writeValueAsString(payload));
                })
                .build();
    }
}
