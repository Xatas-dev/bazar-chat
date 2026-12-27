package builder;

import lombok.experimental.UtilityClass;
import org.bazar.chat.domain.chat.Chat;
import org.bazar.chat.domain.message.Message;

import java.util.UUID;

@UtilityClass
public class MessageBuilder {
    public static final UUID DEFAULT_USER_ID = UUID.fromString("373ca4e6-2367-4a95-aa68-1e54f67bf2e9");

    public static Message buildDefault() {
        Message message = new Message();
        message.setVisible(true);
        message.setChat(ChatBuilder.buildDefault());
        message.setUserId(DEFAULT_USER_ID);
        return message;
    }

    public static Message buildWith(Chat chat) {
        Message message = buildDefault();
        message.setChat(chat);
        message.setVisible(true);
        message.setUserId(JwtBuilder.TEST_USER_ID);
        return message;
    }

    public static Message buildWith(Chat chat, UUID userId, boolean visible) {
        Message message = buildDefault();
        message.setUserId(userId);
        message.setChat(chat);
        message.setVisible(visible);
        return message;
    }

    public static Message buildWith(Chat chat, UUID userId) {
        Message message = buildDefault();
        message.setUserId(userId);
        message.setChat(chat);
        return message;
    }
}
