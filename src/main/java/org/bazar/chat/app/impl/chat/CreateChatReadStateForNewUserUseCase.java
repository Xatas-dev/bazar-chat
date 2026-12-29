package org.bazar.chat.app.impl.chat;

import lombok.RequiredArgsConstructor;
import org.bazar.chat.app.api.chat.ChatReadStateRepository;
import org.bazar.chat.app.api.chat.ChatRepository;
import org.bazar.chat.app.api.chat.CreateChatReadStateForNewUserInbound;
import org.bazar.chat.app.api.chat.dto.CreateChatReadStateDto;
import org.bazar.chat.app.api.exception.BusinessException;
import org.bazar.chat.app.api.exception.ErrorCode;
import org.bazar.chat.app.api.message.MessageRepository;
import org.bazar.chat.domain.chat.Chat;
import org.bazar.chat.domain.chat.ChatReadState;
import org.bazar.chat.domain.message.Message;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CreateChatReadStateForNewUserUseCase implements CreateChatReadStateForNewUserInbound {
    private final ChatRepository chatRepository;
    private final MessageRepository messageRepository;
    private final ChatReadStateRepository chatReadStateRepository;

    @Override
    @Transactional
    public void execute(CreateChatReadStateDto createChatReadStateDto) {
        Chat chat = chatRepository.findBySpaceId(createChatReadStateDto.spaceId())
                .orElseThrow(() -> new BusinessException(ErrorCode.CHAT_BY_SPACE_NOT_FOUND, createChatReadStateDto.spaceId()));
        messageRepository.findLastMessageInChat(chat.getId()).ifPresent(message -> {
            ChatReadState chatReadState = generateChatReadState(chat, message, createChatReadStateDto.userId());
            chatReadStateRepository.save(chatReadState);
        });
    }

    // =================================================================================================================
    // = Implementation
    // =================================================================================================================

    private ChatReadState generateChatReadState(Chat chat, Message message, UUID userId) {
        ChatReadState chatReadState = new ChatReadState();
        chatReadState.setChat(chat);
        chatReadState.setMessage(message);
        chatReadState.setUserId(userId);
        chatReadState.setLastReadAt(Instant.now());
        return chatReadState;
    }
}
