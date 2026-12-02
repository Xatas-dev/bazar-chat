package org.bazar.chat.adapter.outbound.persistence.messagereadreceipt;

import org.bazar.chat.domain.message.MessageReadReceipt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Jpa репозиторий для работы с сущностью информации о прочтении сообщений
 */
public interface MessageReadReceiptJpaRepository extends JpaRepository<MessageReadReceipt, Long> {
    List<MessageReadReceipt> findAllByMessageId(Long messageId);
}
