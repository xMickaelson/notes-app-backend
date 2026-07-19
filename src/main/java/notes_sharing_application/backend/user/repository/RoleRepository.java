package notes_sharing_application.backend.user.repository;

import notes_sharing_application.backend.user.entity.Role;
import notes_sharing_application.backend.user.entity.RoleType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleType name);
}
