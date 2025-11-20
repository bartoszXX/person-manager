package pl.kurs.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.kurs.exception.InvalidSearchValueException;

import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
public abstract class Person {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private String type;
    @NotBlank
    private String firstName;
    @NotBlank
    private String lastName;

    @NotBlank
    @Column(unique = true, length = 11)
    @Pattern(regexp = "\\d{11}", message = "PESEL must be 11 digits")
    private String pesel;

    private LocalDate birthdate;
    @Enumerated(EnumType.STRING)
    private Gender gender;
    @Positive
    private double height;
    @Positive
    private double weight;
    @Email
    private String email;

    @Version
    private long version;

    public Person(String type, String firstName, String lastName, String pesel, double height, double weight, String email, long version) {
        this.type = type;
        this.firstName = firstName;
        this.lastName = lastName;
        setPesel(pesel);
        this.height = height;
        this.weight = weight;
        this.email = email;
        this.version = version;
    }

    public static LocalDate extractBirthdateFromPesel(String pesel) {
        int year = Integer.parseInt(pesel.substring(0, 2));
        int month = Integer.parseInt(pesel.substring(2, 4));
        int day = Integer.parseInt(pesel.substring(4, 6));

        int century = switch (month / 20) {
            case 0 -> 1900;
            case 1 -> 2000;
            case 2 -> 2100;
            case 3 -> 2200;
            case 4 -> 1800;
            default -> throw new InvalidSearchValueException("Invalid PESEL month");
        };

        month = month % 20;
        year += century;

        return LocalDate.of(year, month, day);
    }

    public static Gender extractGenderFromPesel(String pesel) {
        int genderDigit = Character.getNumericValue(pesel.charAt(9));
        return (genderDigit % 2 == 0) ? Gender.FEMALE : Gender.MALE;
    }

    public void setPesel(String pesel) {
        this.pesel = pesel;
        setBirthdate(extractBirthdateFromPesel(pesel));
        setGender(extractGenderFromPesel(pesel));
    }
}
