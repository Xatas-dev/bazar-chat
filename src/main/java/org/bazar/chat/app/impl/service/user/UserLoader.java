package org.bazar.chat.app.impl.service.user;

import lombok.RequiredArgsConstructor;
import org.bazar.chat.app.api.persona.PersonaService;
import org.bazar.chat.app.api.persona.model.UserDto;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class UserLoader {
    private final PersonaService personaService;

    public Map<UUID, UserDto> loadUsers(List<UUID> userIds) {
        List<UUID> distinctIds = userIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        return personaService.getUsersByIds(distinctIds).stream()
                .collect(Collectors.toMap(UserDto::userId, Function.identity()));
    }

    public Optional<UserDto> getUserById(UUID userId) {
        return personaService.getUsersByIds(List.of(userId)).stream()
                .findFirst();
    }
}
