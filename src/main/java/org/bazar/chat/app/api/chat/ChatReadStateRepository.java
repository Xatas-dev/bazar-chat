package org.bazar.chat.app.api.chat;

import org.bazar.chat.domain.chat.ChatReadState;

import java.util.Optional;
import java.util.UUID;

/**
 * Репозиторий для работы с информацией о последней позиции прочтения пользователя в чате
 */
public interface ChatReadStateRepository {
    /**
     * Найти информацию о последней позиции прочтения пользователя по идентификатору чата
     *
     * @param chatId Идентификатор чата
     * @param userId Идентифитор пользователя
     * @return Информация о последней позиции прочтения пользователя в чате
     */
    Optional<ChatReadState> findByChatIdAndUserId(Long chatId, UUID userId);

    /**
     * Сохранить информацию о последней позиции прочтения пользователя по идентификатору чата
     *
     * @param chatReadState Информация о последней позиции прочтения пользователя по идентификатору чата
     */
    void save(ChatReadState chatReadState);

    /**
     * Удалить информацию о последней позиции прочтения пользователя по идентификатору чата
     *
     * @param chatId Идентификатор чата
     * @param userId Идентификатор пользователя
     */
    void deleteByChatIdAndUserId(Long chatId, UUID userId);
}
