package notes_sharing_application.backend.note.mapper;

import lombok.RequiredArgsConstructor;
import notes_sharing_application.backend.note.dto.response.NoteResponse;
import notes_sharing_application.backend.note.entity.Note;
import notes_sharing_application.backend.tag.mapper.TagMapper;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class NoteMapper {

    private final TagMapper tagMapper;

    public NoteResponse toResponse(Note note) {

        return new NoteResponse(
                note.getId(),
                note.getTitle(),
                note.getContent(),
                note.getCreatedAt(),
                note.getUpdatedAt(),
                note.getTags() == null
                        ? Collections.emptySet()
                        : note.getTags()
                        .stream()
                        .map(tagMapper)
                        .collect(Collectors.toSet())
        );
    }
}