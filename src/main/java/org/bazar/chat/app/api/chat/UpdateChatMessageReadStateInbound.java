package org.bazar.chat.app.api.chat;

import org.bazar.chat.app.api.chat.dto.UpdateReadStateDto;

/**
 * Входной интерфейс обновления состояния прочтения сообщения в чате
 */
public interface UpdateChatMessageReadStateInbound {
    /**
     * Обновить состояние прочтения сообщения в чате
     *
     * @param updateReadStateDto Данные для обновления
     */
    void execute(UpdateReadStateDto updateReadStateDto);
}
