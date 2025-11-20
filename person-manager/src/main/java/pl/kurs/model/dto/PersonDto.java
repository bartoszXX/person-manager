package pl.kurs.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import pl.kurs.model.Gender;

import java.time.LocalDate;

@AllArgsConstructor
@Getter
@Setter
public abstract class PersonDto {
    private long id;
    private String firstName;
    private String lastName;
    private LocalDate birthdate;
    private Gender gender;
    private double height;
    private double weight;
    private String email;
    private long version;
}
