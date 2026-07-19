package notes_sharing_application.backend.note.repository;

import notes_sharing_application.backend.note.dto.response.NoteResponse;
import notes_sharing_application.backend.note.entity.Note;
import notes_sharing_application.backend.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NoteRepository extends JpaRepository<Note, Long> {
    List<Note> findByOwnerAndDeletedFalse(User owner);

    Optional<Note> findByIdAndOwnerAndDeletedFalse(Long id, User owner);

    @Query("""
            SELECT n
               FROM Note n
               WHERE n.owner = :owner
                 AND n.deleted = false
                 AND (
                       :search IS NULL
                       OR :search = ''
                       OR LOWER(n.title) LIKE LOWER(CONCAT('%', :search, '%'))
                       OR LOWER(n.content) LIKE LOWER(CONCAT('%', :search, '%'))
                 )
               ORDER BY n.updatedAt DESC
            """)
    List<Note> findNotes(@Param("owner") User owner, @Param("search") String search);
}
