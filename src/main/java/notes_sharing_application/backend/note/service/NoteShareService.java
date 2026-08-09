package notes_sharing_application.backend.note.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import notes_sharing_application.backend.exception.InvalidShareException;
import notes_sharing_application.backend.exception.ResourceNotFoundException;
import notes_sharing_application.backend.exception.ShareNotFoundException;
import notes_sharing_application.backend.note.authorization.NoteAuthorizationService;
import notes_sharing_application.backend.note.authorization.NotePermission;
import notes_sharing_application.backend.note.dto.request.ShareNoteRequest;
import notes_sharing_application.backend.note.dto.request.UpdateSharePermissionRequest;
import notes_sharing_application.backend.note.dto.response.NoteResponse;
import notes_sharing_application.backend.note.dto.response.SharedUserResponse;
import notes_sharing_application.backend.note.entity.Note;
import notes_sharing_application.backend.note.entity.NoteShare;
import notes_sharing_application.backend.note.mapper.NoteMapper;
import notes_sharing_application.backend.note.repository.NoteRepository;
import notes_sharing_application.backend.note.repository.NoteShareRepository;
import notes_sharing_application.backend.user.entity.User;
import notes_sharing_application.backend.user.repository.UserRepository;
import org.apache.tomcat.util.net.openssl.ciphers.Authentication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class NoteShareService {
    @Autowired
    private NoteShareRepository noteShareRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NoteAuthorizationService noteAuthorizationService;

    @Autowired
    private NoteMapper noteMapper;

    private String getCurrentUserEmail() {
        return Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication()).getName();
    }

    @Transactional
    public void shareNote(Long noteId, ShareNoteRequest request) {
        Note note = noteAuthorizationService.authorize(
                noteId,
                NotePermission.MANAGE
        );
        User sharedWith = userRepository
                .findByEmail(request.email())
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "User not found: " + request.email()
                        )
                );

        if (note.getOwner().getId().equals(sharedWith.getId())) {
            throw new InvalidShareException(
                    "You cannot share a note with yourself"
            );
        }

        Optional<NoteShare> existingShare =
                noteShareRepository.findByNoteAndSharedWith(
                        note,
                        sharedWith
                );

        if (existingShare.isPresent()) {

            NoteShare share = existingShare.get();

            share.setPermission(request.permission());

            noteShareRepository.save(share);
        }

        NoteShare share = NoteShare.builder()
                .note(note)
                .sharedWith(sharedWith)
                .permission(request.permission())
                .sharedAt(LocalDateTime.now())
                .build();

        NoteShare saved = noteShareRepository.save(share);
    }

    public List<NoteResponse> getSharedNotes() {
        User currentUser = userRepository
                .findByEmail(getCurrentUserEmail())
                .orElseThrow(() -> new UsernameNotFoundException("User not Found"));

        return noteShareRepository
                .findSharedNotes(currentUser)
                .stream()
                .map(noteMapper::toResponse)
                .toList();
    }

    public List<SharedUserResponse> getSharedUsers(Long noteId) {
        Note note = noteAuthorizationService.authorize(
                noteId,
                NotePermission.MANAGE
        );

        return noteShareRepository.findByNote(note)
                .stream()
                .map(share -> new SharedUserResponse(
                        share.getSharedWith().getId(),
                        share.getSharedWith().getEmail(),
                        share.getSharedWith().getName(),
                        share.getPermission()
                ))
                .toList();
    }

    @Transactional
    public void updatePermission(Long noteId, Long userId, UpdateSharePermissionRequest request) {
        Note note = noteAuthorizationService.authorize(
                noteId,
                NotePermission.MANAGE
        );

        User sharedUser = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User Not Found"));

        NoteShare share = noteShareRepository.findByNoteAndSharedWith(note, sharedUser)
                .orElseThrow(() -> new ShareNotFoundException("Share Not Found"));

        share.setPermission(request.permission());
        noteShareRepository.save(share);
    }

    @Transactional
    public void removeShare(Long noteId, Long userId) {
        Note note = noteAuthorizationService.authorize(
                noteId,
                NotePermission.MANAGE
        );

        User sharedUser = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User Not Found"));

        NoteShare share = noteShareRepository.findByNoteAndSharedWith(note, sharedUser)
                .orElseThrow(() -> new ShareNotFoundException("Share Not Found"));

        noteShareRepository.delete(share);
    }


}
