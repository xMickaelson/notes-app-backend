package notes_sharing_application.backend.note.dto.request;

import jakarta.validation.constraints.NotNull;
import notes_sharing_application.backend.note.enums.SharePermission;

public record UpdateSharePermissionRequest(
        @NotNull
        SharePermission permission
) {
}
