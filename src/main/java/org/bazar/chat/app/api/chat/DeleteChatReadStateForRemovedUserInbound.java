package org.bazar.chat.app.api.chat;

import org.bazar.chat.app.api.chat.dto.DeleteChatReadStateDto;

/**
 * Входной интерфейс для удаления информации о прочтении в чате для добавленного в пространство пользователя
 */
public interface DeleteChatReadStateForRemovedUserInbound {
    /**
     * Удалить информацию о прочтении в чате для добавленного в пространство пользователя
     *
     * @param deleteChatReadStateDto Информация о пространстве и пользователе
     */
    void execute(DeleteChatReadStateDto deleteChatReadStateDto);
}
