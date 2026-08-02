package notes_sharing_application.backend.tag.entity;

import jakarta.persistence.*;
import lombok.*;
import notes_sharing_application.backend.note.entity.Note;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "tags")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tag {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;

    @Column(nullable = false, unique = true)
    private String name;
}
