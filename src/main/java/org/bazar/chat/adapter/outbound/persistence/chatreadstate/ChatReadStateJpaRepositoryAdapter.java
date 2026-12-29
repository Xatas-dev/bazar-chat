package org.bazar.chat.adapter.outbound.persistence.chatreadstate;

import lombok.RequiredArgsConstructor;
import org.bazar.chat.app.api.chat.ChatReadStateRepository;
import org.bazar.chat.domain.chat.ChatReadState;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ChatReadStateJpaRepositoryAdapter implements ChatReadStateRepository {
    private final ChatReadStateJpaRepository chatReadStateJpaRepository;

    @Override
    public Optional<ChatReadState> findByChatIdAndUserId(Long chatId, UUID userId) {
        return chatReadStateJpaRepository.findByChatIdAndUserId(chatId, userId);
    }

    @Override
    public void save(ChatReadState chatReadState) {
        chatReadStateJpaRepository.save(chatReadState);
    }

    @Override
    public void deleteByChatIdAndUserId(Long chatId, UUID userId) {
        chatReadStateJpaRepository.deleteChatReadStateByChatIdAndUserId(chatId, userId);
    }
}
