package pl.kurs.facade;

import pl.kurs.model.Person;
import pl.kurs.model.PersonParameter;
import pl.kurs.model.dto.PersonDto;
import pl.kurs.model.view.PersonView;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public interface PersonFacade<ENTITY extends Person, DTO extends PersonDto, VIEW extends PersonView> extends PersonSpecificationStrategy{

    default ENTITY createPerson(List<PersonParameter> parameters){
        return createPersonInternal(parameters.stream().collect(Collectors.toMap(PersonParameter::getKey, PersonParameter::getValue)));
    }
    ENTITY createPersonInternal(Map<String, String> parameters);

    default String getImportSQL() {
        throw new UnsupportedOperationException("CSV import not supported for this type");

    }
    default Object[] mapCsvArgsToSqlParams(String[] args) {
        throw new UnsupportedOperationException("CSV import not supported for this type");
    }

    DTO  toDto(ENTITY person);

    DTO  toDto(VIEW personView);
}
