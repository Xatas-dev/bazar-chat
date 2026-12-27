package org.bazar.chat.adapter.outbound.persistence.messagereadreceipt;

import lombok.RequiredArgsConstructor;
import org.bazar.chat.app.api.message.MessageReadReceiptRepository;
import org.bazar.chat.domain.message.MessageReadReceipt;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

/**
 * Имплементация репозитория для работы с сущностью информации о прочтении сообщений
 */
@Component
@RequiredArgsConstructor
public class MessageReadReceiptJpaRepositoryAdapter implements MessageReadReceiptRepository {
    private final MessageReadReceiptJpaRepository messageReadReceiptJpaRepository;

    @Override
    public List<MessageReadReceipt> findByMessageId(Long messageId) {
        return messageReadReceiptJpaRepository.findAllByMessageId(messageId);
    }

    @Override
    public void insertReceiptsBetweenMessageIds(UUID userId, Long chatId, Long fromMessageId, Long toMessageId) {
        messageReadReceiptJpaRepository.insertReceipts(userId, chatId, fromMessageId, toMessageId);
    }

    @Override
    public void insertReceiptsBeforeMessageId(UUID userId, Long chatId, Long toMessageId) {
        messageReadReceiptJpaRepository.insertReceipts(userId, chatId, toMessageId);
    }
}
