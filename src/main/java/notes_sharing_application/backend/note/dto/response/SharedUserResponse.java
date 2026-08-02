package notes_sharing_application.backend.note.dto.response;

import notes_sharing_application.backend.note.enums.SharePermission;

public record SharedUserResponse(
        Long userId,
        String email,
        String fullName,
        SharePermission permission
) {
}
