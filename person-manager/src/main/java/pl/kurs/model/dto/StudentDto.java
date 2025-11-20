package pl.kurs.model.dto;

import lombok.Getter;
import lombok.Setter;
import pl.kurs.model.Gender;

import java.time.LocalDate;

@Getter
@Setter
public class StudentDto extends PersonDto {
    private String universityName;
    private int yearOfStudy;
    private String fieldOfStudy;
    private double scholarship;

    public StudentDto(long id, String firstName, String lastName, LocalDate birthdate, Gender gender, double height, double weight, String email, long version, String universityName, int yearOfStudy, String fieldOfStudy, double scholarship) {
        super(id, firstName, lastName, birthdate, gender, height, weight, email, version);
        this.universityName = universityName;
        this.yearOfStudy = yearOfStudy;
        this.fieldOfStudy = fieldOfStudy;
        this.scholarship = scholarship;
    }
}
