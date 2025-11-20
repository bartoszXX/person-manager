package pl.kurs.facade;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import pl.kurs.model.query.SearchPersonQuery;
import pl.kurs.model.view.PersonView;

public interface PersonSpecificationStrategy {
    Predicate toPredicate(Root<PersonView> root, CriteriaQuery<?> query, CriteriaBuilder cb,
                          SearchPersonQuery.QueryCriteria criteria);
}
