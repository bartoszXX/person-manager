package pl.kurs.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import pl.kurs.model.view.PersonView;

public interface PersonViewRepository extends JpaRepository<PersonView, Long>, JpaSpecificationExecutor<PersonView> {

}
