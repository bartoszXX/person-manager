package pl.kurs.model;

import jakarta.persistence.Entity;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Student extends Person {

    private String universityName;
    private int yearOfStudy;
    private String fieldOfStudy;

    @PositiveOrZero(message = "scholarship can not be negative")
    private double scholarship;

    public Student(String type, String firstName, String lastName, String pesel, double height, double weight, String email, long version, String universityName, int yearOfStudy, String fieldOfStudy, double scholarship) {
        super(type, firstName, lastName, pesel, height, weight, email, version);
        this.universityName = universityName;
        this.yearOfStudy = yearOfStudy;
        this.fieldOfStudy = fieldOfStudy;
        this.scholarship = scholarship;
    }
}
