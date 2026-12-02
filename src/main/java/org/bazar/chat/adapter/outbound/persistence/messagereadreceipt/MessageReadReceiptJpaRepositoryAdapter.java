package org.bazar.chat.adapter.outbound.persistence.messagereadreceipt;

import lombok.RequiredArgsConstructor;
import org.bazar.chat.app.api.message.MessageReadReceiptRepository;
import org.bazar.chat.domain.message.MessageReadReceipt;
import org.springframework.stereotype.Component;

import java.util.List;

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
}
