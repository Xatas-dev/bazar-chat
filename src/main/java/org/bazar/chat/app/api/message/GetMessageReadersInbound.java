package org.bazar.chat.app.api.message;

import org.bazar.chat.app.api.message.dto.GetMessageReadersDto;
import org.bazar.chat.app.api.message.dto.GetMessageReadersResultDto;

public interface GetMessageReadersInbound {
    GetMessageReadersResultDto execute(GetMessageReadersDto getMessageReadersDto);
}
