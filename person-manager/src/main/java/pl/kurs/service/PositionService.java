package pl.kurs.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.kurs.model.Employee;
import pl.kurs.model.Position;
import pl.kurs.model.command.CreateEmployeePositionCommand;
import pl.kurs.model.dto.PositionDto;
import pl.kurs.repository.PositionRepository;
import pl.kurs.repository.EmployeeRepository;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class PositionService {
    private final EmployeeRepository employeeRepository;
    private final PositionRepository positionRepository;

    @Transactional
    public PositionDto createPosition(long id, CreateEmployeePositionCommand command) {
        Employee employee = employeeRepository.findByIdWithLocking(id)
                .orElseThrow(() -> new EntityNotFoundException("Person id %d not found".formatted(id)));

        LocalDate fromDate = LocalDate.parse(command.getFromDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        LocalDate toDate = LocalDate.parse(command.getToDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        checkIfEmployeeHasPositionAtGivenTime(employee, fromDate, toDate);

        return PositionDto.toDto(positionRepository.save(new Position(command.getPosition(), command.getSalary(), employee, fromDate, toDate)));
    }

    private void checkIfEmployeeHasPositionAtGivenTime(Employee employee, LocalDate newFrom, LocalDate newTo) {
        boolean conflict = employee.getPositions().stream().anyMatch(p -> {
            LocalDate existingFrom = p.getFromDate();
            LocalDate existingTo = p.getToDate() != null ? p.getToDate() : LocalDate.MAX;

            return !(newTo.isBefore(existingFrom) || newFrom.isAfter(existingTo));
        });

        if (conflict) {
            throw new IllegalStateException("Position at given time already exists");
        }
    }
}
