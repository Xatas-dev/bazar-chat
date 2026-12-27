package org.bazar.chat.adapter.outbound.persistence.messagereadreceipt;

import org.bazar.chat.domain.message.MessageReadReceipt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

/**
 * Jpa репозиторий для работы с сущностью информации о прочтении сообщений
 */
public interface MessageReadReceiptJpaRepository extends JpaRepository<MessageReadReceipt, Long> {
    List<MessageReadReceipt> findAllByMessageId(Long messageId);

    @Modifying
    @Query(value = """
        INSERT INTO message_read_receipt (user_id, message_id)
        SELECT :userId, m.id
        FROM message m
        WHERE m.chat_id = :chatId AND m.id > :from AND m.id <= :to AND m.visible = true AND m.user_id <> :userId
        ON CONFLICT (message_id, user_id) DO NOTHING
        """, nativeQuery = true)
    void insertReceipts(UUID userId, Long chatId, Long from, Long to);

    @Modifying
    @Query(value = """
        INSERT INTO message_read_receipt (user_id, message_id)
        SELECT :userId, m.id
        FROM message m
        WHERE m.chat_id = :chatId AND m.id <= :to AND m.visible = true AND m.user_id <> :userId
        ON CONFLICT (message_id, user_id) DO NOTHING
        """, nativeQuery = true)
    void insertReceipts(UUID userId, Long chatId, Long to);
}
