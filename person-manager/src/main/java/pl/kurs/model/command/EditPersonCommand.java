package pl.kurs.model.command;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import pl.kurs.model.PersonParameter;
import pl.kurs.validation.annotation.CheckPersonType;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class EditPersonCommand {
    @CheckPersonType
    private String classType;
    private List<PersonParameter> parameters;
    private Long version;

}
