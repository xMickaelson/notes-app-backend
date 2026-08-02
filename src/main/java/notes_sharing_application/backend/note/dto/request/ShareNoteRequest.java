package notes_sharing_application.backend.note.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import notes_sharing_application.backend.note.enums.SharePermission;

public record ShareNoteRequest(
        @NotBlank
        @Email
        String email,

        @NotNull
        SharePermission permission
) {

}
