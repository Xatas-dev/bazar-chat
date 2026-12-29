package org.bazar.chat.app.api.chat;

import org.bazar.chat.app.api.chat.dto.CreateChatReadStateDto;

/**
 * Входной интерфейс для создания информации о прочтении в чате для добавленного в пространство пользователя
 */
public interface CreateChatReadStateForNewUserInbound {
    /**
     * Создать информацию о прочтении в чате для добавленного в пространство пользователя
     *
     * @param createChatReadStateDto Информация о пространстве и пользователе
     */
    void execute(CreateChatReadStateDto createChatReadStateDto);
}
