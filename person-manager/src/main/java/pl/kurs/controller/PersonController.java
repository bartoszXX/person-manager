package pl.kurs.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.kurs.model.command.CreatePersonCommand;
import pl.kurs.model.command.EditPersonCommand;
import pl.kurs.model.dto.PersonDto;
import pl.kurs.model.query.SearchPersonQuery;
import pl.kurs.service.PersonService;

@RestController
@RequestMapping("/api/v1/people")
@RequiredArgsConstructor
@Slf4j
public class PersonController {

    private final PersonService personService;

    @PostMapping("/_search")
    public ResponseEntity<Page<PersonDto>> searchPeople(@PageableDefault Pageable pageable, @RequestBody SearchPersonQuery query) {
        log.info("searchPeople({})", query);
        return ResponseEntity.ok(personService.search(pageable, query));
    }

    @PostMapping
    public ResponseEntity<PersonDto> addPerson(@RequestBody @Valid CreatePersonCommand command) {
        log.info("addPerson({})", command);
        return ResponseEntity.status(HttpStatus.CREATED).body(personService.create(command));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PersonDto> updatePerson(@PathVariable long id, @RequestBody @Valid EditPersonCommand command) {
        log.info("updatePerson({},{})", id, command);
        return ResponseEntity.ok(personService.update(id, command));
    }
}
