package org.bazar.chat.app.api.message;

import org.bazar.chat.domain.message.MessageReadReceipt;

import java.util.List;
import java.util.UUID;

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

    /**
     * Сохранить информацию о прочтении сообщений пользователем в чате между идентификаторами сообщений
     *
     * @param userId Идентификатор пользователя
     * @param chatId Идентификатор чата
     * @param fromMessageId Нижняя граница
     * @param toMessageId Верхняя граница
     */
    void insertReceiptsBetweenMessageIds(UUID userId, Long chatId, Long fromMessageId, Long toMessageId);

    /**
     * Сохранить информацию о прочтении сообщений пользователем в чате по идентификатору сообщения
     *
     * @param userId Идентификатор пользователя
     * @param chatId Идентификатор чата
     * @param toMessageId До какого сообщения сохранять
     */
    void insertReceiptsBeforeMessageId(UUID userId, Long chatId, Long toMessageId);
}
