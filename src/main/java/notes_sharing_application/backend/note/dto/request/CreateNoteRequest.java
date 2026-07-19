package notes_sharing_application.backend.note.dto.request;

public record CreateNoteRequest(
        String title,
        String content
) {
}
