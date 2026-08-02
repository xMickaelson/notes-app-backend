package notes_sharing_application.backend.note.authorization;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import notes_sharing_application.backend.exception.ResourceNotFoundException;
import notes_sharing_application.backend.note.entity.Note;
import notes_sharing_application.backend.note.entity.NoteShare;
import notes_sharing_application.backend.note.enums.SharePermission;
import notes_sharing_application.backend.note.repository.NoteRepository;
import notes_sharing_application.backend.note.repository.NoteShareRepository;
import notes_sharing_application.backend.user.entity.User;
import notes_sharing_application.backend.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Transactional
public class NoteAuthorizationService {
    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private NoteShareRepository noteShareRepository;

    @Autowired
    private UserRepository userRepository;

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User Not Found"));
    }

    public Note authorize(Long noteId, NotePermission notePermission) {
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new ResourceNotFoundException("Note Not Found"));

        User currentUser = getCurrentUser();

        if (note.getOwner().getId().equals(currentUser.getId())) {
            return note;
        }

        NoteShare share = noteShareRepository
                .findByNoteAndSharedWith(note, currentUser)
                .orElseThrow(() -> new AccessDeniedException("You don't have access to this Note"));

        switch (notePermission) {
            case READ:
                return note;

            case EDIT:
                if (share.getPermission() == SharePermission.EDIT) {
                    return note;
                }
                break;

            case MANAGE:
                break;
        }

        throw new AccessDeniedException(
                "You don't have permission to perform this action"
        );
    }
}
