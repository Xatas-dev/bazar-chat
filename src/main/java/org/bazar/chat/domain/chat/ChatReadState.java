package org.bazar.chat.domain.chat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.bazar.chat.domain.DomainObject;
import org.bazar.chat.domain.message.Message;

import java.time.Instant;
import java.util.UUID;

/**
 * Информация о последней позиции прочтения пользователя в чате
 */
@Getter
@Setter
@Entity
@Table(name = "chat_read_state")
public class ChatReadState extends DomainObject {
    /**
     * Чат
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chat_id")
    private Chat chat;

    /**
     * Идентификатор пользователя
     */
    @Column(name = "user_id")
    private UUID userId;

    /**
     * Последнее прочитанное сообщение
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "last_read_message_id")
    private Message message;

    /**
     * Дата и время последнего обновления статуса прочтения
     */
    @Column(name = "last_read_at")
    private Instant lastReadAt;
}
