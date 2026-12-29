package org.bazar.chat.app.impl.chat;

import lombok.RequiredArgsConstructor;
import org.bazar.chat.app.api.chat.ChatReadStateRepository;
import org.bazar.chat.app.api.chat.ChatRepository;
import org.bazar.chat.app.api.chat.DeleteChatReadStateForRemovedUserInbound;
import org.bazar.chat.app.api.chat.dto.DeleteChatReadStateDto;
import org.bazar.chat.app.api.exception.BusinessException;
import org.bazar.chat.app.api.exception.ErrorCode;
import org.bazar.chat.domain.chat.Chat;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class DeleteChatReadStateForRemovedUserUseCase implements DeleteChatReadStateForRemovedUserInbound {
    private final ChatRepository chatRepository;
    private final ChatReadStateRepository chatReadStateRepository;

    @Override
    @Transactional
    public void execute(DeleteChatReadStateDto deleteChatReadStateDto) {
        Chat chat = chatRepository.findBySpaceId(deleteChatReadStateDto.spaceId())
                .orElseThrow(() -> new BusinessException(ErrorCode.CHAT_BY_SPACE_NOT_FOUND, deleteChatReadStateDto.spaceId()));
        chatReadStateRepository.deleteByChatIdAndUserId(chat.getId(), deleteChatReadStateDto.userId());
    }
}
