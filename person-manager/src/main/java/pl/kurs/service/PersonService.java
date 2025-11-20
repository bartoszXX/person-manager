package pl.kurs.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.kurs.facade.PersonFacade;
import pl.kurs.facade.PersonSpecificationStrategy;
import pl.kurs.model.Person;
import pl.kurs.model.command.CreatePersonCommand;
import pl.kurs.model.command.EditPersonCommand;
import pl.kurs.model.dto.PersonDto;
import pl.kurs.model.query.SearchPersonQuery;
import pl.kurs.model.view.PersonView;
import pl.kurs.repository.PersonRepository;
import pl.kurs.repository.PersonViewRepository;
import pl.kurs.specification.PersonViewSpecification;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PersonService {
    private final Validator validator;

    private final PersonRepository personRepository;
    private final PersonViewRepository personViewRepository;
    private final Map<String, PersonFacade> facades;
    private final List<PersonSpecificationStrategy> strategies;


    @Transactional(readOnly = true)
    public Page<PersonDto> search(Pageable pageable, SearchPersonQuery query) {
        return personViewRepository.findAll(new PersonViewSpecification(query, strategies), pageable)
                .map(this::mapToDtoFromView);
    }

    @Transactional
    public PersonDto create(CreatePersonCommand command) {
        PersonFacade facade = facades.get(command.getClassType().toLowerCase() + "Facade");

        Person person = facade.createPerson(command.getParameters());
        validatePerson(person);

        return facade.toDto(personRepository.save(person));
    }

    @Transactional
    public PersonDto update(long id, EditPersonCommand command) {
        PersonFacade facade = facades.get(command.getClassType().toLowerCase() + "Facade");

        Person person = personRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Person id %d not found".formatted(id)));

        Person copy = facade.createPerson(command.getParameters());
        copy.setId(person.getId());
        copy.setVersion(command.getVersion());

        validatePerson(copy);

        return facade.toDto(personRepository.saveAndFlush(copy));
    }

    private void validatePerson(Person person) {
        Set<ConstraintViolation<Person>> violations = validator.validate(person);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }

    private PersonDto mapToDtoFromView(PersonView view) {
        PersonFacade facade = facades.get(view.getType().toLowerCase() + "Facade");
        return facade.toDto(view);
    }
}

