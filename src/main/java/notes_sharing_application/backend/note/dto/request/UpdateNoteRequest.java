package notes_sharing_application.backend.note.dto.request;

public record UpdateNoteRequest(
        String title,
        String content
) {
}
