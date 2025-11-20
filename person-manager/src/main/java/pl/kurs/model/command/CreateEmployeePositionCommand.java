package pl.kurs.model.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class CreateEmployeePositionCommand {
    @NotBlank
    private String position;
    @PositiveOrZero
    private Double salary;
    @NotNull
    private Long employeeId;
    @NotBlank
    @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "From date must be in format yyyy-MM-dd")
    private String fromDate;
    @NotBlank
    @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "From date must be in format yyyy-MM-dd")
    private String toDate;
}
