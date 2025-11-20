package pl.kurs.model.dto;

import pl.kurs.model.Position;

import java.time.LocalDate;

public record PositionDto(long id, String position, double salary, long employeeId, LocalDate fromDate,
                          LocalDate toDate) {
    public static PositionDto toDto(Position position) {
        return new PositionDto(position.getId(),
                position.getPosition(),
                position.getSalary(),
                position.getEmployee().getId(),
                position.getFromDate(),
                position.getToDate());
    }
}
