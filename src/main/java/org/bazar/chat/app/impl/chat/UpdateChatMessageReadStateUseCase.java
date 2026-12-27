package org.bazar.chat.app.impl.chat;

import lombok.RequiredArgsConstructor;
import org.bazar.chat.app.api.auth.AuthenticationService;
import org.bazar.chat.app.api.chat.ChatReadStateRepository;
import org.bazar.chat.app.api.chat.ChatRepository;
import org.bazar.chat.app.api.chat.UpdateChatMessageReadStateInbound;
import org.bazar.chat.app.api.chat.dto.UpdateReadStateDto;
import org.bazar.chat.app.api.exception.BusinessException;
import org.bazar.chat.app.api.exception.ErrorCode;
import org.bazar.chat.app.api.message.MessageReadReceiptRepository;
import org.bazar.chat.app.api.message.MessageRepository;
import org.bazar.chat.domain.chat.Chat;
import org.bazar.chat.domain.chat.ChatReadState;
import org.bazar.chat.domain.message.Message;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class UpdateChatMessageReadStateUseCase implements UpdateChatMessageReadStateInbound {
    private final MessageRepository messageRepository;
    private final ChatRepository chatRepository;
    private final ChatReadStateRepository chatReadStateRepository;
    private final MessageReadReceiptRepository messageReadReceiptRepository;
    private final AuthenticationService authenticationService;

    @Override
    @Transactional
    public void execute(UpdateReadStateDto updateReadStateDto) {
        Long chatId = updateReadStateDto.chatId();
        Long lastReadMessageId = updateReadStateDto.lastReadMessageId();
        Message message = messageRepository.findByIdAndChatId(lastReadMessageId, chatId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MESSAGE_NOT_FOUND, lastReadMessageId));

        UUID userId = authenticationService.getAuthenticatedUserId();

        Optional<ChatReadState> optChatReadState = chatReadStateRepository.findByChatIdAndUserId(chatId, userId);
        Instant currentDateTime = Instant.now();
        if (optChatReadState.isPresent()) {
            ChatReadState chatReadState = optChatReadState.get();
            if (chatReadState.getMessage().getId() >= updateReadStateDto.lastReadMessageId()) {
                return;
            }
            messageReadReceiptRepository.insertReceiptsBetweenMessageIds(
                    userId,
                    chatId,
                    chatReadState.getMessage().getId(),
                    updateReadStateDto.lastReadMessageId()
            );

            chatReadState.setMessage(message);
            chatReadState.setLastReadAt(currentDateTime);
        } else {
            Chat chat = chatRepository.getReference(chatId);
            ChatReadState newChatReadState = generateChatReadState(chat, message, userId, currentDateTime);
            chatReadStateRepository.save(newChatReadState);
            messageReadReceiptRepository.insertReceiptsBeforeMessageId(
                    userId,
                    chatId,
                    updateReadStateDto.lastReadMessageId()
            );
        }
    }

    // =================================================================================================================
    // = Implementation
    // =================================================================================================================

    private ChatReadState generateChatReadState(Chat chat, Message message, UUID userId, Instant currentDateTime) {
        ChatReadState chatReadState = new ChatReadState();
        chatReadState.setChat(chat);
        chatReadState.setMessage(message);
        chatReadState.setUserId(userId);
        chatReadState.setLastReadAt(currentDateTime);
        return chatReadState;
    }
}
