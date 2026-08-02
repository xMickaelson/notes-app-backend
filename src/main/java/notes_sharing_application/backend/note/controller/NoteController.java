package notes_sharing_application.backend.note.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import notes_sharing_application.backend.common.dto.PageResponse;
import notes_sharing_application.backend.note.dto.request.CreateNoteRequest;
import notes_sharing_application.backend.note.dto.request.ShareNoteRequest;
import notes_sharing_application.backend.note.dto.request.UpdateNoteRequest;
import notes_sharing_application.backend.note.dto.response.NoteResponse;
import notes_sharing_application.backend.note.service.NoteService;
import notes_sharing_application.backend.note.service.NoteShareService;
import notes_sharing_application.backend.tag.dto.request.UpdateTagsRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Notes")
@RestController
@RequestMapping("/api/notes")
public class NoteController {
    @Autowired
    private NoteService noteService;

    @Autowired
    private NoteShareService noteShareService;

    @PostMapping
    public ResponseEntity<NoteResponse> create(
            @RequestBody CreateNoteRequest request
    ) {
        return ResponseEntity.ok(
                noteService.create(request)
        );
    }

    @GetMapping
    public ResponseEntity<PageResponse<NoteResponse>> getAllNotes(
            @PageableDefault(
                    size = 10,
                    sort = "updatedAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable,
            @RequestParam(required = false)
            String search
    ) {
        return ResponseEntity.ok(
                noteService.getAllNotes(search, pageable)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<NoteResponse> getNoteById(@PathVariable Long id) {
        return ResponseEntity.ok(
                noteService.getNoteById(id)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<NoteResponse> updateNote(
            @PathVariable Long id,
            @RequestBody UpdateNoteRequest request
    ) {
        return ResponseEntity.ok(
                noteService.updateNote(id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNote(
            @PathVariable Long id
    ) {
        noteService.deleteNote(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/archive")
    public ResponseEntity<Void> archiveNote(@PathVariable Long id) {
        noteService.archiveNote(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/share")
    public ResponseEntity<Void> shareNote(
            @PathVariable Long id,
            @Valid @RequestBody ShareNoteRequest shareNoteRequest
    ) {
        noteShareService.shareNote(id, shareNoteRequest);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/tags")
    public ResponseEntity<NoteResponse> updateTags(
            @PathVariable Long id,

            @Valid
            @RequestBody UpdateTagsRequest updateTagsRequest
    ) {
        return ResponseEntity.ok(
                noteService.updateTags(id, updateTagsRequest)
        );
    }
}

