package pl.kurs.facade;

import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.kurs.model.Employee;
import pl.kurs.model.dto.EmployeeDto;
import pl.kurs.model.query.SearchPersonQuery;
import pl.kurs.model.view.EmployeeView;
import pl.kurs.model.view.PersonView;

import java.time.LocalDate;
import java.util.Map;

import static pl.kurs.model.Person.extractBirthdateFromPesel;
import static pl.kurs.model.Person.extractGenderFromPesel;
import static pl.kurs.specification.PersonViewSpecification.*;

@Component("employeeFacade")
@RequiredArgsConstructor
public class EmployeeFacade implements PersonFacade<Employee, EmployeeDto, EmployeeView> {

    @Override
    public Employee createPersonInternal(Map<String, String> parameters) {
        Employee employee = new Employee();

        employee.setType("employee");
        employee.setFirstName(parameters.get("firstName"));
        employee.setLastName(parameters.get("lastName"));
        employee.setPesel(parameters.get("pesel"));
        employee.setHeight(Double.parseDouble(parameters.get("height")));
        employee.setWeight(Double.parseDouble(parameters.get("weight")));
        employee.setEmail(parameters.get("email"));
        employee.setEmploymentStartDate(LocalDate.parse(parameters.get("employmentStartDate")));

        return employee;
    }

    @Override
    public EmployeeDto toDto(Employee employee) {
        return new EmployeeDto(
                employee.getId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getBirthdate(),
                employee.getGender(),
                employee.getHeight(),
                employee.getWeight(),
                employee.getEmail(),
                employee.getVersion(),
                employee.getEmploymentStartDate(),
                employee.getCurrentPosition(),
                employee.getSalary(),
                employee.getPositions().size()
        );
    }

    @Override
    public EmployeeDto toDto(EmployeeView view) {
        return new EmployeeDto(
                view.getId(),
                view.getFirstName(),
                view.getLastName(),
                view.getBirthdate(),
                view.getGender(),
                view.getHeight(),
                view.getWeight(),
                view.getEmail(),
                view.getVersion(),
                view.getEmploymentStartDate(),
                view.getCurrentPosition(),
                view.getSalary(),
                view.getPositions()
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
                    employment_start_date,
                    dtype
                )
                VALUES (
                    DEFAULT, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, ?, 'Employee'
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
                birthdate,                       // birthdate
                genderName,                    // gender
                Double.parseDouble(args[4]),      // height
                Double.parseDouble(args[5]),      // weight
                args[6],                          // email
                LocalDate.parse(args[7])          // employmentStartDate
        };
    }

    @Override
    public Predicate toPredicate(Root<PersonView> root, CriteriaQuery<?> query, CriteriaBuilder cb, SearchPersonQuery.QueryCriteria criteria) {

        return switch (criteria.getKey().toLowerCase()) {
            case "employmentstartdate" -> buildDatePredicate(root.get("employmentStartDate"), criteria, cb);
            case "currentposition" -> buildStringPredicate(root.get("currentPosition"), criteria, cb);
            case "salary" -> buildDoublePredicate(root.get("salary"), criteria, cb);
            case "positions" -> switch (criteria.getOperation()) {
                case "eq" -> cb.equal(root.get("positions"), Integer.parseInt(criteria.getValue().toString()));
                case "from" -> cb.greaterThanOrEqualTo(root.get("positions"), Integer.parseInt(criteria.getValue().toString()));
                case "to" -> cb.lessThanOrEqualTo(root.get("positions"), Integer.parseInt(criteria.getValue().toString()));
                default -> throw new UnsupportedOperationException("Invalid operation for positions");
            };
            default -> null;
        };
    }
}