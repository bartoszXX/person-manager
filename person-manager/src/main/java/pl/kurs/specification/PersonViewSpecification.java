package pl.kurs.specification;

import jakarta.persistence.criteria.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import pl.kurs.exception.InvalidSearchValueException;
import pl.kurs.facade.PersonSpecificationStrategy;
import pl.kurs.model.Gender;
import pl.kurs.model.query.SearchPersonQuery;
import pl.kurs.model.view.PersonView;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@RequiredArgsConstructor
@Getter
public class PersonViewSpecification implements Specification<PersonView> {

    private final SearchPersonQuery searchPersonQuery;
    private final List<PersonSpecificationStrategy> strategies;

    @Override
    public Predicate toPredicate(Root<PersonView> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
        Predicate typePredicate = getTypePredicate(root, cb);
        Predicate firstNamePredicate = getFirstNamePredicate(root, cb);
        Predicate lastNamePredicate = getLastNamePredicate(root, cb);
        Predicate agePredicate = getAgePredicate(root, cb);
        Predicate peselPredicate = getPeselPredicate(root, cb);
        Predicate genderPredicate = getGenderPredicate(root, cb);
        Predicate heightPredicate = getHeightPredicate(root, cb);
        Predicate weightPredicate = getWeightPredicate(root, cb);
        Predicate emailPredicate = getEmailPredicate(root, cb);

        List<Predicate> predicates = new ArrayList<>(Arrays.asList(
                typePredicate,
                firstNamePredicate,
                lastNamePredicate,
                agePredicate,
                peselPredicate,
                genderPredicate,
                heightPredicate,
                weightPredicate,
                emailPredicate
        ));
        predicates.addAll(getTypeSpecificPredicates(root, query, cb));
        predicates.removeIf(Objects::isNull);

        return cb.and(predicates.toArray(new Predicate[0]));
    }

    public static Predicate buildDoublePredicate(Expression<Double> numericField, SearchPersonQuery.QueryCriteria criteria, CriteriaBuilder cb) {
        Double value = Double.valueOf(criteria.getValue().toString());

        return switch (criteria.getOperation()) {
            case "from" -> cb.greaterThanOrEqualTo(numericField, value);
            case "to" -> cb.lessThanOrEqualTo(numericField, value);
            case "eq" -> cb.equal(numericField, value);
            default ->
                    throw new UnsupportedOperationException("Operation '" + criteria.getOperation() + "' not supported");
        };
    }

    public static Predicate buildIntegerPredicate(Expression<Integer> numericField, SearchPersonQuery.QueryCriteria criteria, CriteriaBuilder cb) {
        Integer value = Integer.valueOf(criteria.getValue().toString());

        return switch (criteria.getOperation()) {
            case "from" -> cb.greaterThanOrEqualTo(numericField, value);
            case "to" -> cb.lessThanOrEqualTo(numericField, value);
            case "eq" -> cb.equal(numericField, value);
            default ->
                    throw new UnsupportedOperationException("Operation '" + criteria.getOperation() + "' not supported");
        };
    }

    public static Predicate buildStringPredicate(Expression<String> field, SearchPersonQuery.QueryCriteria criteria, CriteriaBuilder cb) {
        String value = criteria.getValue().toString().toLowerCase();

        return cb.like(cb.lower(field), "%" + value + "%");
    }

    public static Predicate buildDatePredicate(Expression<LocalDate> dateField, SearchPersonQuery.QueryCriteria criteria, CriteriaBuilder cb) {
        LocalDate value = LocalDate.parse(criteria.getValue().toString());

        return switch (criteria.getOperation().toLowerCase()) {
            case "from" -> cb.greaterThanOrEqualTo(dateField, value);
            case "to" -> cb.lessThanOrEqualTo(dateField, value);
            case "eq" -> cb.equal(dateField, value);
            default ->
                    throw new UnsupportedOperationException("Operation '" + criteria.getOperation() + "' not supported");
        };
    }

    private Predicate getFirstNamePredicate(Root<PersonView> root, CriteriaBuilder cb) {
        return searchPersonQuery.getCriteria().stream()
                .map(criteria -> {
                    if ("firstName".equalsIgnoreCase(criteria.getKey())) {
                        return cb.like(cb.lower(root.get("firstName")), "%" + criteria.getValue().toString().toLowerCase() + "%");
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .reduce(cb::or)
                .orElse(null);
    }

    private Predicate getLastNamePredicate(Root<PersonView> root, CriteriaBuilder cb) {
        return searchPersonQuery.getCriteria().stream()
                .map(criteria -> {
                    if ("lastName".equalsIgnoreCase(criteria.getKey())) {
                        return cb.like(cb.lower(root.get("lastName")), "%" + criteria.getValue().toString().toLowerCase() + "%");
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .reduce(cb::or)
                .orElse(null);
    }

    private Predicate getAgePredicate(Root<PersonView> root, CriteriaBuilder cb) {
        return searchPersonQuery.getCriteria().stream()
                .filter(criteria -> "age".equalsIgnoreCase(criteria.getKey()))
                .map(criteria -> {
                    int years = Integer.parseInt(criteria.getValue().toString());
                    LocalDate thresholdDate = LocalDate.now().minusYears(years);

                    return switch (criteria.getOperation().toLowerCase()) {
                        case "from" -> cb.lessThanOrEqualTo(root.get("birthdate"), thresholdDate);
                        case "to" -> cb.greaterThanOrEqualTo(root.get("birthdate"), thresholdDate);
                        case "eq" -> cb.between(root.get("birthdate"),
                                thresholdDate.minusYears(1).plusDays(1),
                                thresholdDate);
                        default -> throw new UnsupportedOperationException("Operation '" + criteria.getOperation() + "' not supported for age");
                    };
                })
                .filter(Objects::nonNull)
                .reduce(cb::and)
                .orElse(null);
    }

    private Predicate getPeselPredicate(Root<PersonView> root, CriteriaBuilder cb) {
        return searchPersonQuery.getCriteria().stream()
                .map(criteria -> {
                    if ("pesel".equalsIgnoreCase(criteria.getKey())) {
                        return cb.like(cb.lower(root.get("pesel")), "%" + criteria.getValue().toString().toLowerCase() + "%");
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .reduce(cb::or)
                .orElse(null);
    }

    private Predicate getGenderPredicate(Root<PersonView> root, CriteriaBuilder cb) {
        return searchPersonQuery.getCriteria().stream()
                .map(criteria -> {
                    if ("gender".equalsIgnoreCase(criteria.getKey())) {
                        try {
                            Gender genderValue = Gender.valueOf(criteria.getValue().toString().toUpperCase());
                            return cb.equal(root.get("gender"), genderValue);
                        } catch (IllegalArgumentException e) {
                            throw new InvalidSearchValueException("Invalid value for field gender: " + criteria.getValue().toString());
                        }
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .reduce(cb::or)
                .orElse(null);
    }

    private Predicate getHeightPredicate(Root<PersonView> root, CriteriaBuilder cb) {
        return searchPersonQuery.getCriteria().stream()
                .filter(criteria -> "height".equalsIgnoreCase(criteria.getKey()))
                .map(criteria -> {
                    Double value = Double.valueOf(criteria.getValue().toString());
                    return switch (criteria.getOperation()) {
                        case "from" -> cb.greaterThanOrEqualTo(root.get("height"), value);
                        case "to" -> cb.lessThanOrEqualTo(root.get("height"), value);
                        case "eq" -> cb.equal(root.get("height"), value);
                        default ->
                                throw new UnsupportedOperationException("Operation '" + criteria.getOperation() + "' not supported");
                    };
                })
                .filter(Objects::nonNull)
                .reduce(cb::and)
                .orElse(null);
    }

    private Predicate getWeightPredicate(Root<PersonView> root, CriteriaBuilder cb) {
        return searchPersonQuery.getCriteria().stream()
                .filter(criteria -> "weight".equalsIgnoreCase(criteria.getKey()))
                .map(criteria -> {
                    Double value = Double.valueOf(criteria.getValue().toString());
                    return switch (criteria.getOperation()) {
                        case "from" -> cb.greaterThanOrEqualTo(root.get("weight"), value);
                        case "to" -> cb.lessThanOrEqualTo(root.get("weight"), value);
                        case "eq" -> cb.equal(root.get("weight"), value);
                        default ->
                                throw new UnsupportedOperationException("Operation '" + criteria.getOperation() + "' not supported");
                    };
                })
                .filter(Objects::nonNull)
                .reduce(cb::and)
                .orElse(null);
    }

    private Predicate getEmailPredicate(Root<PersonView> root, CriteriaBuilder cb) {
        return searchPersonQuery.getCriteria().stream()
                .map(criteria -> {
                    if ("email".equalsIgnoreCase(criteria.getKey())) {
                        return cb.like(cb.lower(root.get("email")), "%" + criteria.getValue().toString().toLowerCase() + "%");
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .reduce(cb::or)
                .orElse(null);
    }

    private Predicate getTypePredicate(Root<PersonView> root, CriteriaBuilder cb) {
        return searchPersonQuery.getCriteria().stream()
                .map(criteria -> {
                    if ("type".equalsIgnoreCase(criteria.getKey())) {
                        return cb.equal(root.get("type"), criteria.getValue().toString().toLowerCase());
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .reduce(cb::or)
                .orElse(null);
    }

    private boolean isHandledByBuiltInPredicates(String key) {
        return List.of("type", "firstName", "lastName", "age", "pesel", "gender", "height", "weight", "email")
                .contains(key.toLowerCase());
    }

    private List<Predicate> getTypeSpecificPredicates(Root<PersonView> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
        return searchPersonQuery.getCriteria().stream()
                .filter(criteria -> !isHandledByBuiltInPredicates(criteria.getKey()))
                .map(criteria -> strategies.stream()
                        .map(s -> s.toPredicate(root, query, cb, criteria))
                        .filter(Objects::nonNull)
                        .reduce(cb::and)
                        .orElse(null)
                )
                .filter(Objects::nonNull)
                .toList();
    }

}
