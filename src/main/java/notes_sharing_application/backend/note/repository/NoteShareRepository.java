package notes_sharing_application.backend.note.repository;

import notes_sharing_application.backend.note.entity.Note;
import notes_sharing_application.backend.note.entity.NoteShare;
import notes_sharing_application.backend.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NoteShareRepository extends JpaRepository<NoteShare, Long> {
    Optional<NoteShare> findByNoteAndSharedWith(Note note, User sharedWith);

    List<NoteShare> findByNote(Note note);

    List<NoteShare> findBySharedWith(User sharedWith);

    boolean existsByNoteAndSharedWith(
            Note note,
            User sharedWith
    );

    void deleteByNoteAndSharedWith(
            Note note,
            User sharedWith
    );

    @Query("""
            SELECT ns.note
            FROM NoteShare ns
            WHERE ns.sharedWith = :user
            AND ns.note.deleted = false
            ORDER BY ns.note.updatedAt DESC
            """)
    List<Note> findSharedNotes(@Param("user") User user);

    @Query("""
            SELECT n.owner
            FROM Note n
            WHERE n.id = :noteId
            """)
    Optional<User> findOwnerByNoteId(@Param("noteId") Long noteId);
}
