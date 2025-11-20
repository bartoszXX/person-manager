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
public class Retiree extends Person {

    @PositiveOrZero
    private double pension;

    private int yearsWorked;

    public Retiree(String type, String firstName, String lastName, String pesel, double height, double weight, String email, long version, double pension, int yearsWorked) {
        super(type, firstName, lastName, pesel, height, weight, email, version);
        this.pension = pension;
        this.yearsWorked = yearsWorked;
    }
}
