package pl.kurs.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.kurs.model.command.CreateEmployeePositionCommand;
import pl.kurs.model.dto.PositionDto;
import pl.kurs.service.PositionService;

@RestController
@RequestMapping("/api/v1/positions")
@RequiredArgsConstructor
@Slf4j
public class PositionController {

    private final PositionService positionService;

    @PostMapping("/{employeeId}")
    public ResponseEntity<PositionDto> createPosition(@PathVariable long employeeId, @RequestBody @Valid CreateEmployeePositionCommand command) {
        log.info("createPosition({},{})", employeeId, command);
        return ResponseEntity.status(HttpStatus.CREATED).body(positionService.createPosition(employeeId, command));
    }
}
