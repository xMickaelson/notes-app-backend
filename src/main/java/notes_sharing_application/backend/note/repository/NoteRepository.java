package notes_sharing_application.backend.note.repository;

import notes_sharing_application.backend.note.entity.Note;
import notes_sharing_application.backend.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.swing.text.html.Option;
import java.util.List;
import java.util.Optional;

public interface NoteRepository extends JpaRepository<Note, Long> {
    Page<Note> findByOwnerAndDeletedFalse(User owner, Pageable pageable);

    Optional<Note> findByOwnerAndId(User owner, Long id);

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
            """)
    Page<Note> findNotes(
            @Param("owner") User owner,
            @Param("search") String search, Pageable pageable);
}
