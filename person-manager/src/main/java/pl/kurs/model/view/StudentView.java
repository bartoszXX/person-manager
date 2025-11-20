package pl.kurs.model.view;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "studentview")
@NoArgsConstructor
@Getter
public class StudentView extends PersonView {
    private String universityName;
    private Integer yearOfStudy;
    private String fieldOfStudy;
    private Double scholarship;
}
