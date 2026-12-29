package org.bazar.chat.adapter.outbound.persistence.chatreadstate;

import org.bazar.chat.domain.chat.ChatReadState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Jpa-репозиторий для работы с информацией о последней позиции прочтения пользователя в чате
 */
public interface ChatReadStateJpaRepository extends JpaRepository<ChatReadState, Long> {
    Optional<ChatReadState> findByChatIdAndUserId(Long chatId, UUID userId);

    void deleteChatReadStateByChatIdAndUserId(Long chatId, UUID userId);
}
