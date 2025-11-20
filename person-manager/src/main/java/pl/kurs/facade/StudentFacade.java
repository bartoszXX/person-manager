package pl.kurs.facade;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Component;
import pl.kurs.model.Student;
import pl.kurs.model.dto.StudentDto;
import pl.kurs.model.query.SearchPersonQuery;
import pl.kurs.model.view.PersonView;
import pl.kurs.model.view.StudentView;

import java.time.LocalDate;
import java.util.Map;

import static pl.kurs.model.Person.extractBirthdateFromPesel;
import static pl.kurs.model.Person.extractGenderFromPesel;
import static pl.kurs.specification.PersonViewSpecification.*;

@Component("studentFacade")
public class StudentFacade implements PersonFacade<Student, StudentDto, StudentView> {
    @Override
    public Student createPersonInternal(Map<String, String> parameters) {
        Student student = new Student();

        student.setType("student");
        student.setFirstName(parameters.get("firstName"));
        student.setLastName(parameters.get("lastName"));
        student.setPesel(parameters.get("pesel"));
        student.setHeight(Double.parseDouble(parameters.get("height")));
        student.setWeight(Double.parseDouble(parameters.get("weight")));
        student.setEmail(parameters.get("email"));

        student.setUniversityName(parameters.get("universityName"));
        student.setYearOfStudy(Integer.parseInt(parameters.get("yearOfStudy")));
        student.setFieldOfStudy(parameters.get("fieldOfStudy"));
        student.setScholarship(Double.parseDouble(parameters.get("scholarship")));

        return student;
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
            university_name,
            year_of_study,
            field_of_study,
            scholarship,
            dtype
        )
        VALUES (
            DEFAULT, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, ?, ?, ?, ?, 'Student'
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
                birthdate,                      // birthdate
                genderName,                  // gender
                Double.parseDouble(args[4]),      // height
                Double.parseDouble(args[5]),      // weight
                args[6],                          // email
                args[7],                          // universityName
                Integer.parseInt(args[8]),       // yearOfStudy
                args[9],                         // fieldOfStudy
                Double.parseDouble(args[10])      // scholarship
        };
    }

    @Override
    public StudentDto toDto(Student student) {
        return new StudentDto(
                student.getId(),
                student.getFirstName(),
                student.getLastName(),
                student.getBirthdate(),
                student.getGender(),
                student.getHeight(),
                student.getWeight(),
                student.getEmail(),
                student.getVersion(),
                student.getUniversityName(),
                student.getYearOfStudy(),
                student.getFieldOfStudy(),
                student.getScholarship()
        );
    }

    @Override
    public StudentDto toDto(StudentView student) {
        return new StudentDto(
                student.getId(),
                student.getFirstName(),
                student.getLastName(),
                student.getBirthdate(),
                student.getGender(),
                student.getHeight(),
                student.getWeight(),
                student.getEmail(),
                student.getVersion(),
                student.getUniversityName(),
                student.getYearOfStudy(),
                student.getFieldOfStudy(),
                student.getScholarship()
        );
    }

    @Override
    public Predicate toPredicate(Root<PersonView> root, CriteriaQuery<?> query, CriteriaBuilder cb, SearchPersonQuery.QueryCriteria criteria) {
        return switch (criteria.getKey().toLowerCase()) {
            case "universityname" -> buildStringPredicate(root.get("universityName"), criteria, cb);
            case "yearofstudy" -> buildIntegerPredicate(root.get("yearOfStudy"), criteria, cb);
            case "fieldofstudy" -> buildStringPredicate(root.get("fieldOfStudy"), criteria, cb);
            case "scholarship" -> buildDoublePredicate(root.get("scholarship"), criteria, cb);
            default -> null;
        };
    }
}
