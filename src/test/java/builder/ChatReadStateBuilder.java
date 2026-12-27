package builder;

import lombok.experimental.UtilityClass;
import org.bazar.chat.domain.chat.Chat;
import org.bazar.chat.domain.chat.ChatReadState;
import org.bazar.chat.domain.message.Message;

import java.time.Instant;
import java.util.UUID;

@UtilityClass
public class ChatReadStateBuilder {
    public static final UUID DEFAULT_USER_ID = UUID.fromString("35074bc7-f127-4282-900a-ba95fe7283e8");

    public static ChatReadState buildDefault() {
        ChatReadState chatReadState = new ChatReadState();
        chatReadState.setChat(ChatBuilder.buildDefault());
        chatReadState.setMessage(MessageBuilder.buildDefault());
        chatReadState.setUserId(DEFAULT_USER_ID);
        chatReadState.setLastReadAt(Instant.now());
        return chatReadState;
    }

    public static ChatReadState buildWith(Message message, Chat chat, UUID userId) {
        ChatReadState chatReadState = buildDefault();
        chatReadState.setMessage(message);
        chatReadState.setChat(chat);
        chatReadState.setUserId(userId);
        return chatReadState;
    }
}
