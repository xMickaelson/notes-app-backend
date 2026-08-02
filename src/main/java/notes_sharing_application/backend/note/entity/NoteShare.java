package notes_sharing_application.backend.note.entity;

import jakarta.persistence.*;
import lombok.*;
import notes_sharing_application.backend.note.enums.SharePermission;
import notes_sharing_application.backend.user.entity.User;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "note_share",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_note_shared_user",
                        columnNames = {"note_id", "shared_with_id"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NoteShare {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "note_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_note_share_note")
    )
    private Note note;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(
            name = "shared_with_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_note_share_user")

    )
    private User sharedWith;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private SharePermission permission;

    @Column(nullable = false)
    private LocalDateTime sharedAt;
}
