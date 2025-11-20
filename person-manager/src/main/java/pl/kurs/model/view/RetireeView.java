package pl.kurs.model.view;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(name = "retireeview")
@NoArgsConstructor
public class RetireeView extends PersonView {
    private Double pension;
    private Integer yearsWorked;
}