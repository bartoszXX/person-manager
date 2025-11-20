package pl.kurs.model.view;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "employeeview")
@NoArgsConstructor
@Getter
public class EmployeeView extends PersonView {
    private LocalDate employmentStartDate;
    private String currentPosition;
    @Column(name = "current_salary")
    private Double salary;
    @Column(name = "positions_count")
    private Integer positions;
}
