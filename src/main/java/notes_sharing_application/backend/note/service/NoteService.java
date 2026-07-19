package notes_sharing_application.backend.note.service;

import notes_sharing_application.backend.note.dto.request.CreateNoteRequest;
import notes_sharing_application.backend.note.dto.request.UpdateNoteRequest;
import notes_sharing_application.backend.note.dto.response.NoteResponse;
import notes_sharing_application.backend.note.entity.Note;
import notes_sharing_application.backend.note.repository.NoteRepository;
import notes_sharing_application.backend.user.entity.User;
import notes_sharing_application.backend.user.repository.UserRepository;
import org.apache.tomcat.util.net.openssl.ciphers.Authentication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class NoteService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NoteRepository noteRepository;

    public void deleteNote(Long noteId) {
        User user = userRepository.findByEmail(getCurrentUserEmail()).orElseThrow();
        Note note = noteRepository.findByIdAndOwnerAndDeletedFalse(noteId, user).orElseThrow(() -> new RuntimeException("Note Not Found"));

        note.setDeleted(true);
        noteRepository.save(note);
    }

    public NoteResponse updateNote(Long id, UpdateNoteRequest updateNoteRequest) {
        User user = userRepository.findByEmail(getCurrentUserEmail()).orElseThrow();
        Note note = noteRepository.findByIdAndOwnerAndDeletedFalse(id, user).orElseThrow(() -> new RuntimeException("Note Not Found"));

        if (updateNoteRequest.title() != null) {
            note.setTitle(updateNoteRequest.title());
        }

        if (updateNoteRequest.content() != null) {
            note.setContent(updateNoteRequest.content());
        }

        Note updateNote = noteRepository.save(note);
        return mapToResponse(updateNote);
    }

    public NoteResponse getNoteById(Long noteId) {
        User user = userRepository.findByEmail(getCurrentUserEmail()).orElseThrow();
        Note note = noteRepository
                .findByIdAndOwnerAndDeletedFalse(noteId, user)
                .orElseThrow(() ->
                        new RuntimeException("Note not found")
                );

        return mapToResponse(note);
    }
    
    public List<NoteResponse> getAllNotes(String search) {
        User user = userRepository.findByEmail(getCurrentUserEmail()).orElseThrow();
        return noteRepository.findNotes(user, search)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public NoteResponse create(CreateNoteRequest request) {
        User user = userRepository.findByEmail(
                getCurrentUserEmail()
        ).orElseThrow();

        Note note = Note.builder()
                .title(request.title())
                .content(request.content())
                .owner(user)
                .build();

        note = noteRepository.save(note);
        return mapToResponse(note);
    }

    private NoteResponse mapToResponse(Note note) {
        return new NoteResponse(
                note.getId(),
                note.getTitle(),
                note.getContent(),
                note.getCreatedAt(),
                note.getUpdatedAt()
        );
    }

    private String getCurrentUserEmail() {
        return Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication()).getName();
    }
}
