package org.bazar.chat.domain.message;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.bazar.chat.domain.DomainObject;

import java.util.UUID;

/**
 * Информация о прочтении конкретных сообщений пользователями
 */
@Getter
@Setter
@Entity
@Table(name = "message_read_receipt")
public class MessageReadReceipt extends DomainObject {
    /**
     * Идентификатор пользователя
     */
    @Column(name = "user_id")
    private UUID userId;

    /**
     * Сообщение
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "message_id")
    private Message message;
}
