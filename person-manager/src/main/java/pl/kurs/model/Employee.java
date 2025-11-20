package pl.kurs.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Employee extends Person {

    private LocalDate employmentStartDate;

    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL)
    private Set<Position> positions = new HashSet<>();

    public Employee(String type, String firstName, String lastName, String pesel, double height, double weight, String email, long version, LocalDate employmentStartDate) {
        super(type, firstName, lastName, pesel, height, weight, email, version);
        this.employmentStartDate = employmentStartDate;
    }

    @Transient
    public String getCurrentPosition() {
        LocalDate today = LocalDate.now();
        return positions.stream()
                .filter(p -> !p.getFromDate().isAfter(today) &&
                        (p.getToDate() == null || !p.getToDate().isBefore(today)))
                .map(Position::getPosition)
                .findFirst()
                .orElse(null);
    }

    @Transient
    public Double getSalary() {
        LocalDate today = LocalDate.now();
        return positions.stream()
                .filter(p -> !p.getFromDate().isAfter(today) &&
                        (p.getToDate() == null || !p.getToDate().isBefore(today)))
                .map(Position::getSalary)
                .findFirst()
                .orElse(null);
    }
}
