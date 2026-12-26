package org.bazar.chat.adapter.outbound.outbox;

import org.bazar.chat.app.api.message.dto.event.MessageCreatedEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class OutboxMessageMapperTest {
    private static final String EMOJI = "\uD83D\uDE00";

    private final OutboxMessageMapper mapper = Mappers.getMapper(OutboxMessageMapper.class);

    @Test
    @DisplayName("Текст до 512 символов включительно передаётся целиком")
    void textWithinLimit() {
        String text = "a".repeat(512);

        assertEquals("hello", mapTextPreview("hello"));
        assertEquals(text, mapTextPreview(text));
    }

    @Test
    @DisplayName("Текст длиннее 512 символов обрезается")
    void longText() {
        assertEquals("a".repeat(512), mapTextPreview("a".repeat(513)));
    }

    @Test
    @DisplayName("Эмодзи (суррогатная пара) считается одним символом и не разрезается пополам")
    void doesNotSplitSurrogatePair() {
        assertEquals(EMOJI.repeat(512), mapTextPreview(EMOJI.repeat(512)));
        assertEquals("a".repeat(511) + EMOJI, mapTextPreview("a".repeat(511) + EMOJI + "b"));
    }

    @Test
    @DisplayName("null остаётся null")
    void nullText() {
        assertNull(mapTextPreview(null));
    }

    private String mapTextPreview(String content) {
        return mapper.map(new MessageCreatedEvent(
                3L, 2L, content, Instant.EPOCH, UUID.randomUUID(), null, null, List.of(), Set.of(), 1L)).content();
    }
}
