package pl.kurs.facade;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Component;
import pl.kurs.model.Retiree;
import pl.kurs.model.dto.RetireeDto;
import pl.kurs.model.query.SearchPersonQuery;
import pl.kurs.model.view.PersonView;
import pl.kurs.model.view.RetireeView;

import java.time.LocalDate;
import java.util.Map;

import static pl.kurs.model.Person.extractBirthdateFromPesel;
import static pl.kurs.model.Person.extractGenderFromPesel;
import static pl.kurs.specification.PersonViewSpecification.buildDoublePredicate;
import static pl.kurs.specification.PersonViewSpecification.buildIntegerPredicate;

@Component("retireeFacade")
public class RetireeFacade implements PersonFacade<Retiree, RetireeDto, RetireeView> {

    @Override
    public Retiree createPersonInternal(Map<String, String> parameters) {
        Retiree retiree = new Retiree();

        retiree.setType("retiree");
        retiree.setFirstName(parameters.get("firstName"));
        retiree.setLastName(parameters.get("lastName"));
        retiree.setPesel(parameters.get("pesel"));
        retiree.setHeight(Double.parseDouble(parameters.get("height")));
        retiree.setWeight(Double.parseDouble(parameters.get("weight")));
        retiree.setEmail(parameters.get("email"));

        retiree.setPension(Double.parseDouble(parameters.get("pension")));
        retiree.setYearsWorked(Integer.parseInt(parameters.get("yearsWorked")));

        return retiree;
    }

    @Override
    public RetireeDto toDto(Retiree retiree) {
        return new RetireeDto(
                retiree.getId(),
                retiree.getFirstName(),
                retiree.getLastName(),
                retiree.getBirthdate(),
                retiree.getGender(),
                retiree.getHeight(),
                retiree.getWeight(),
                retiree.getEmail(),
                retiree.getVersion(),
                retiree.getPension(),
                retiree.getYearsWorked()
        );
    }


    @Override
    public RetireeDto toDto(RetireeView retiree) {
        return new RetireeDto(
                retiree.getId(),
                retiree.getFirstName(),
                retiree.getLastName(),
                retiree.getBirthdate(),
                retiree.getGender(),
                retiree.getHeight(),
                retiree.getWeight(),
                retiree.getEmail(),
                retiree.getVersion(),
                retiree.getPension(),
                retiree.getYearsWorked()
        );
    }

    @Override
    public String getImportSQL() {
        return """
        INSERT INTO person (
            id,
            type,
            first_name,
            last_name,
            pesel,
            birthdate,
            gender,
            height,
            weight,
            email,
            version,
            pension,
            years_worked,
            dtype
        )
        VALUES (
            DEFAULT, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, ?, ?, 'Retiree'
        )
        """;
    }

    @Override
    public Object[] mapCsvArgsToSqlParams(String[] args) {
        String pesel = args[3];
        LocalDate birthdate = extractBirthdateFromPesel(pesel);
        String genderName = extractGenderFromPesel(pesel).name();

        return new Object[]{
                args[0],                          // type
                args[1],                          // firstName
                args[2],                          // lastName
                pesel,                          // pesel
                birthdate,                        // birthdate
                genderName,                    // gender
                Double.parseDouble(args[4]),      // height
                Double.parseDouble(args[5]),      // weight
                args[6],                          // email
                Double.parseDouble(args[7]),      // pension
                Integer.parseInt(args[8])        // yearsWorked
        };

    }


    @Override
    public Predicate toPredicate(Root<PersonView> root, CriteriaQuery<?> query, CriteriaBuilder cb, SearchPersonQuery.QueryCriteria criteria) {
        return switch (criteria.getKey().toLowerCase()) {
            case "pension" -> buildDoublePredicate(root.get("pension"), criteria, cb);
            case "yearsworked" -> buildIntegerPredicate(root.get("yearsWorked"), criteria, cb);
            default -> null;
        };
    }
}
