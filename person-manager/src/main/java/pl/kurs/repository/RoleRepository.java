package pl.kurs.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.kurs.model.Role;

public interface RoleRepository extends JpaRepository<Role, Long> {
}
