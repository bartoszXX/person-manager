package pl.kurs.model.view;

import jakarta.persistence.*;
import lombok.Getter;
import pl.kurs.model.Gender;

import java.time.LocalDate;

@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
@Getter
public abstract class PersonView {

    @Id
    private Long id;
    private String type;
    private String firstName;
    private String lastName;
    private LocalDate birthdate;
    @Enumerated(EnumType.STRING)
    private Gender gender;
    private Double height;
    private Double weight;
    private String email;
    private Long version;
}
