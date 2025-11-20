package pl.kurs.model.dto;

import lombok.Getter;
import lombok.Setter;
import pl.kurs.model.Gender;

import java.time.LocalDate;

@Getter
@Setter
public class EmployeeDto extends PersonDto {
    private LocalDate employmentStartDate;
    private String currentPosition;
    private Double salary;
    private int positions;

    public EmployeeDto(long id, String firstName, String lastName, LocalDate birthdate, Gender gender, double height, double weight, String email, long version, LocalDate employmentStartDate, String currentPosition, Double salary, int positions) {
        super(id, firstName, lastName, birthdate, gender, height, weight, email, version);
        this.employmentStartDate = employmentStartDate;
        this.currentPosition = currentPosition;
        this.salary = salary;
        this.positions = positions;
    }
}
