package builder;

import lombok.experimental.UtilityClass;
import org.bazar.chat.adapter.inbound.kafka.dto.SpaceMembershipEventDto;

import java.time.Instant;
import java.util.UUID;

import static org.bazar.chat.adapter.inbound.kafka.dto.SpaceMembershipEventType.Added;
import static org.bazar.chat.adapter.inbound.kafka.dto.SpaceMembershipEventType.Removed;

@UtilityClass
public class SpaceMembershipEventDtoBuilder {
    public static SpaceMembershipEventDto buildAdded(Long spaceId, UUID userId) {
        return new SpaceMembershipEventDto(Added, spaceId, userId, Instant.now(), null, null);
    }

    public static SpaceMembershipEventDto buildRemoved(Long spaceId, UUID userId) {
        return new SpaceMembershipEventDto(Removed, spaceId, userId, Instant.now(), null, null);
    }
}
