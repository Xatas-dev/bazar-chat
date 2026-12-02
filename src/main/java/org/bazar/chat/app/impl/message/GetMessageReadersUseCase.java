package org.bazar.chat.app.impl.message;

import lombok.RequiredArgsConstructor;
import org.bazar.chat.app.api.exception.BusinessException;
import org.bazar.chat.app.api.exception.ErrorCode;
import org.bazar.chat.app.api.message.GetMessageReadersInbound;
import org.bazar.chat.app.api.message.MessageReadReceiptRepository;
import org.bazar.chat.app.api.message.MessageRepository;
import org.bazar.chat.app.api.message.dto.AuthorDto;
import org.bazar.chat.app.api.message.dto.GetMessageReadersDto;
import org.bazar.chat.app.api.message.dto.GetMessageReadersResultDto;
import org.bazar.chat.app.api.persona.model.UserDto;
import org.bazar.chat.app.impl.service.user.UserLoader;
import org.bazar.chat.domain.message.MessageReadReceipt;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GetMessageReadersUseCase implements GetMessageReadersInbound {
    private final MessageRepository messageRepository;
    private final MessageReadReceiptRepository messageReadReceiptRepository;
    private final UserLoader userLoader;
    private final MessageMapper messageMapper;

    @Override
    public GetMessageReadersResultDto execute(GetMessageReadersDto getMessageReadersDto) {
        Long messageId = getMessageReadersDto.messageId();
        messageRepository.findByIdAndChatId(messageId, getMessageReadersDto.chatId())
                .orElseThrow(() -> new BusinessException(ErrorCode.MESSAGE_NOT_FOUND, messageId));

        return getMessageReaders(messageId);
    }

    // =================================================================================================================
    // = Implementation
    // =================================================================================================================

    private GetMessageReadersResultDto getMessageReaders(Long messageId) {
        List<MessageReadReceipt> messageReadReceipts = messageReadReceiptRepository.findByMessageId(messageId);
        List<UUID> userIds = getUserIds(messageReadReceipts);
        Map<UUID, UserDto> userMap = userLoader.loadUsers(userIds);

        List<AuthorDto> authors = messageReadReceipts.stream()
                .map(messageReadReceipt -> {
                    UserDto user = userMap.get(messageReadReceipt.getUserId());
                    return messageMapper.toAuthorDto(user);
                })
                .toList();

        return new GetMessageReadersResultDto(authors);
    }

    private List<UUID> getUserIds(List<MessageReadReceipt> messageReadReceipts) {
        return messageReadReceipts.stream()
                .map(MessageReadReceipt::getUserId)
                .toList();
    }
}
