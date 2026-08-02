package notes_sharing_application.backend.note.service;

import jakarta.transaction.Transactional;
import notes_sharing_application.backend.common.dto.PageResponse;
import notes_sharing_application.backend.common.mapper.PageMapper;
import notes_sharing_application.backend.exception.ResourceNotFoundException;
import notes_sharing_application.backend.note.authorization.NoteAuthorizationService;
import notes_sharing_application.backend.note.authorization.NotePermission;
import notes_sharing_application.backend.note.dto.request.CreateNoteRequest;
import notes_sharing_application.backend.note.dto.request.UpdateNoteRequest;
import notes_sharing_application.backend.note.dto.response.NoteResponse;
import notes_sharing_application.backend.note.entity.Note;
import notes_sharing_application.backend.note.mapper.NoteMapper;
import notes_sharing_application.backend.note.repository.NoteRepository;
import notes_sharing_application.backend.tag.dto.request.UpdateTagsRequest;
import notes_sharing_application.backend.tag.entity.Tag;
import notes_sharing_application.backend.tag.mapper.TagMapper;
import notes_sharing_application.backend.tag.repository.TagRepository;
import notes_sharing_application.backend.user.entity.User;
import notes_sharing_application.backend.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class NoteService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private NoteAuthorizationService noteAuthorizationService;

    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private TagMapper tagMapper;

    @Autowired
    private NoteMapper noteMapper;

    public void deleteNote(Long noteId) {
        Note note = noteAuthorizationService.authorize(
                noteId,
                NotePermission.MANAGE
        );

        note.setDeleted(true);
        noteRepository.save(note);
    }

    public NoteResponse updateNote(Long id, UpdateNoteRequest updateNoteRequest) {
        Note note = noteAuthorizationService.authorize(
                id,
                NotePermission.EDIT
        );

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
        Note note = noteAuthorizationService.authorize(
                noteId,
                NotePermission.READ
        );
        return mapToResponse(note);
    }

    public PageResponse<NoteResponse> getAllNotes(String search, Pageable pageable) {
        User user = userRepository.findByEmail(getCurrentUserEmail()).orElseThrow(() ->
                new UsernameNotFoundException("Authenticated User Not Found")
        );
        Page<NoteResponse> page = noteRepository.findNotes(user, search, pageable)
                .map(noteMapper::toResponse);

        return PageMapper.from(page);
    }

    public NoteResponse create(CreateNoteRequest request) {
        User user = userRepository.findByEmail(
                getCurrentUserEmail()
        ).orElseThrow(() -> new UsernameNotFoundException("Authenticated User Not Found"));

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
                note.getUpdatedAt(),
                note.getTags().stream().map(tagMapper)
                        .collect(Collectors.toSet())
        );
    }

    private String getCurrentUserEmail() {
        return Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication()).getName();
    }

    public void archiveNote(Long noteId) {
        Note note = noteAuthorizationService.authorize(
                noteId,
                NotePermission.MANAGE
        );

        if (note.isDeleted()) {
            throw new IllegalStateException("Deleted Note cannot be archived.");
        }

        note.setArchived(true);
        noteRepository.save(note);
    }

    @Transactional
    public NoteResponse updateTags(
            Long noteId,
            UpdateTagsRequest updateTagsRequest
    ) {
        Note note = noteAuthorizationService.authorize(
                noteId,
                NotePermission.MANAGE
        );

        Set<Tag> tags = new HashSet<>(
                tagRepository.findAllById(updateTagsRequest.tagIds())
        );

        if (tags.size() != updateTagsRequest.tagIds().size()) {
            throw new ResourceNotFoundException("One or more tags were not found.");
        }
        note.setTags(tags);

        Note updatedNote = noteRepository.save(note);
        return mapToResponse(updatedNote);
    }
}
