package pl.kurs.model.dto;

import lombok.Getter;
import lombok.Setter;
import pl.kurs.model.Gender;

import java.time.LocalDate;

@Getter
@Setter
public class RetireeDto extends PersonDto{
    private double pension;
    private int yearsWorked;

    public RetireeDto(long id, String firstName, String lastName, LocalDate birthdate, Gender gender, double height, double weight, String email, long version, double pension, int yearsWorked) {
        super(id, firstName, lastName, birthdate, gender, height, weight, email, version);
        this.pension = pension;
        this.yearsWorked = yearsWorked;
    }
}
