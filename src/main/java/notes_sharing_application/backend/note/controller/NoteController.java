package notes_sharing_application.backend.note.controller;

import notes_sharing_application.backend.note.dto.request.CreateNoteRequest;
import notes_sharing_application.backend.note.dto.request.UpdateNoteRequest;
import notes_sharing_application.backend.note.dto.response.NoteResponse;
import notes_sharing_application.backend.note.service.NoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notes")
public class NoteController {
    @Autowired
    private NoteService noteService;

    @PostMapping
    public ResponseEntity<NoteResponse> create(
            @RequestBody CreateNoteRequest request
    ) {
        return ResponseEntity.ok(
                noteService.create(request)
        );
    }

    @GetMapping
    public ResponseEntity<List<NoteResponse>> getAllNotes(
            @RequestParam(required = false)
            String search
    ) {
        return ResponseEntity.ok(
                noteService.getAllNotes(search)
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
}

