package notes_sharing_application.backend.note.dto.response;

import notes_sharing_application.backend.tag.dto.response.TagResponse;

import java.time.Instant;
import java.util.Set;

public record NoteResponse(
        Long id,
        String title,
        String content,
        Instant createdAt,
        Instant updatedAt,
        Set<TagResponse> tags
) {
}
