package builder;

import lombok.experimental.UtilityClass;
import org.bazar.chat.domain.message.Message;
import org.bazar.chat.domain.message.MessageReadReceipt;

import java.util.UUID;

@UtilityClass
public class MessageReadReceiptBuilder {
    public MessageReadReceipt buildWith(Message message, UUID userId) {
        MessageReadReceipt messageReadReceipt = new MessageReadReceipt();
        messageReadReceipt.setMessage(message);
        messageReadReceipt.setUserId(userId);
        return messageReadReceipt;
    }
}
