package notes_sharing_application.backend.tag.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record UpdateTagsRequest(
        @NotNull
        Set<Long> tagIds
) {
}
