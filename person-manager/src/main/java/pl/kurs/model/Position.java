package pl.kurs.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Position {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String position;

    @PositiveOrZero
    private double salary;

    @ManyToOne
    @JoinColumn(name = "employee_id")
    private Employee employee;

    private LocalDate fromDate;
    private LocalDate toDate;

    public Position(String position, double salary, Employee employee, LocalDate fromDate, LocalDate toDate) {
        this.position = position;
        this.salary = salary;
        this.employee = employee;
        this.fromDate = fromDate;
        this.toDate = toDate;
    }
}

