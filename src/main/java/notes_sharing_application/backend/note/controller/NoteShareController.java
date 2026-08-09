package notes_sharing_application.backend.note.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import notes_sharing_application.backend.note.dto.request.ShareNoteRequest;
import notes_sharing_application.backend.note.dto.request.UpdateSharePermissionRequest;
import notes_sharing_application.backend.note.dto.response.NoteResponse;
import notes_sharing_application.backend.note.dto.response.SharedUserResponse;
import notes_sharing_application.backend.note.service.NoteShareService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Note Sharing")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/note-shares")
public class NoteShareController {

    private final NoteShareService noteShareService;

    @PostMapping("/{noteId}/share")
    public ResponseEntity<Void> shareNote(
            @PathVariable Long noteId,
            @Valid @RequestBody ShareNoteRequest shareNoteRequest
    ) {
        noteShareService.shareNote(noteId, shareNoteRequest);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/shared")
    public ResponseEntity<List<NoteResponse>> getSharedNotes() {
        return ResponseEntity.ok(
                noteShareService.getSharedNotes()
        );
    }

    @GetMapping("/{noteId}/shares")
    public ResponseEntity<List<SharedUserResponse>> getSharedUsers(
            @PathVariable Long noteId
    ) {
        return ResponseEntity.ok(
                noteShareService.getSharedUsers(noteId)
        );
    }

    @PutMapping("/{noteId}/share/{userId}")
    public ResponseEntity<Void> updatePermission(
            @PathVariable Long noteId,
            @PathVariable Long userId,
            @Valid @RequestBody UpdateSharePermissionRequest request
    ) {
        noteShareService.updatePermission(
                noteId,
                userId,
                request
        );

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{noteId}/share/{userId}")
    public ResponseEntity<Void> removeShare(
            @PathVariable Long noteId,
            @PathVariable Long userId
    ) {
        noteShareService.removeShare(noteId, userId);

        return ResponseEntity.noContent().build();
    }
}