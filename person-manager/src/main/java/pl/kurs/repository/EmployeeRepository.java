package pl.kurs.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import pl.kurs.model.Employee;
import pl.kurs.model.dto.EmployeeDto;

import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    @Query("select e from Employee e where e.id = ?1")
    @Lock(LockModeType.PESSIMISTIC_READ)
    Optional<Employee> findByIdWithLocking(Long employeeId);

    @Query("""
        SELECT new pl.kurs.model.dto.EmployeeDto(
            e.id,
            e.firstName,
            e.lastName,
            e.birthdate,
            e.gender,
            e.height,
            e.weight,
            e.email,
            e.version,
            e.employmentStartDate,
            (
                SELECT p.position 
                FROM Position p 
                WHERE p.employee = e 
                ORDER BY p.fromDate DESC LIMIT 1
            ),
            (
                SELECT p.salary 
                FROM Position p 
                WHERE p.employee = e 
                ORDER BY p.fromDate DESC LIMIT 1
            ),
            SIZE(e.positions)
        )
        FROM Employee e
        LEFT JOIN e.positions p
        WHERE e.id = :employeeId
    """)
    Optional<EmployeeDto> findByIdWithPositions(Long employeeId);

}
