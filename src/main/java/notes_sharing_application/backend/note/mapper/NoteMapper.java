package notes_sharing_application.backend.note.mapper;

import notes_sharing_application.backend.note.dto.response.NoteResponse;
import notes_sharing_application.backend.note.entity.Note;

public class NoteMapper {
    public static NoteResponse toResponse(Note note) {
        return new NoteResponse(
                note.getId(),
                note.getTitle(),
                note.getContent(),
                note.getCreatedAt(),
                note.getUpdatedAt()
        );
    }
}
