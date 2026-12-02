package org.bazar.chat.app.api.message;

import org.bazar.chat.domain.message.MessageReadReceipt;

import java.util.List;

/**
 * Репозиторий для работы с сущностью информации о прочтении сообщений
 */
public interface MessageReadReceiptRepository {
    /**
     * Найти иннформацию о прочтении конкретного сообщения
     *
     * @param messageId Идентификатор сообщения
     * @return Информация о прочтении сообщения
     */
    List<MessageReadReceipt> findByMessageId(Long messageId);
}
