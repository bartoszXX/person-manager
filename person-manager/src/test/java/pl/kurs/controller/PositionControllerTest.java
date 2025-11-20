package pl.kurs.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import pl.kurs.Application;
import pl.kurs.model.PersonParameter;
import pl.kurs.model.command.CreateEmployeePositionCommand;
import pl.kurs.model.command.CreatePersonCommand;
import pl.kurs.model.dto.EmployeeDto;
import pl.kurs.repository.EmployeeRepository;
import pl.kurs.repository.PersonRepository;
import pl.kurs.repository.PersonViewRepository;
import pl.kurs.repository.PositionRepository;
import pl.kurs.service.PersonService;
import pl.kurs.service.PositionService;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = Application.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PositionControllerTest {
    @Autowired
    private MockMvc postman;

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private PersonViewRepository personViewRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private PositionRepository positionRepository;

    @Autowired
    private PersonService personService;

    @Autowired
    private PositionService positionService;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("DELETE FROM position");
        jdbcTemplate.execute("DELETE FROM person");
    }

    @WithMockUser(username = "employee", roles = "EMPLOYEE")
    @Test
    void shouldAddPositionToEmployee() throws Exception {
        long id = personService.create(new CreatePersonCommand(
                "employee",
                List.of(
                        new PersonParameter("firstName", "Anna"),
                        new PersonParameter("lastName", "Nowak"),
                        new PersonParameter("pesel", "90010112345"),
                        new PersonParameter("height", "165"),
                        new PersonParameter("weight", "60"),
                        new PersonParameter("email", "anna.nowak@company.pl"),
                        new PersonParameter("employmentStartDate", "2021-04-01")
                )
        )).getId();

        CreateEmployeePositionCommand command = new CreateEmployeePositionCommand(
                "Software Engineer",
                8500.00,
                id,
                "2025-01-01",
                LocalDate.now().toString()
        );

        String json = objectMapper.writeValueAsString(command);

        postman.perform(post("/api/v1/positions/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.position").value(command.getPosition()))
                .andExpect(jsonPath("$.salary").value(command.getSalary()))
                .andExpect(jsonPath("$.employeeId").value(command.getEmployeeId()))
                .andExpect(jsonPath("$.fromDate").value(command.getFromDate()))
                .andExpect(jsonPath("$.toDate").value(command.getToDate()));

        EmployeeDto employee = employeeRepository.findByIdWithPositions(id).get();

        assertEquals("Software Engineer", employee.getCurrentPosition());
        assertEquals(8500.00, employee.getSalary());
        assertEquals(1, employee.getPositions());
    }

    @WithMockUser(username = "employee", roles = "EMPLOYEE")
    @Test
    void shouldNotAddPositionToEmployeeIfDatesOverlap() throws Exception {
        long id = personService.create(new CreatePersonCommand(
                "employee",
                List.of(
                        new PersonParameter("firstName", "Anna"),
                        new PersonParameter("lastName", "Nowak"),
                        new PersonParameter("pesel", "90010112345"),
                        new PersonParameter("height", "165"),
                        new PersonParameter("weight", "60"),
                        new PersonParameter("email", "anna.nowak@company.pl"),
                        new PersonParameter("employmentStartDate", "2021-04-01")
                )
        )).getId();

        positionService.createPosition(id, new CreateEmployeePositionCommand(
                "Software Engineer",
                8500.00,
                id,
                "2025-01-01",
                "2026-01-01"
        ));

        CreateEmployeePositionCommand command = new CreateEmployeePositionCommand(
                "scrum master",
                18500.00,
                id,
                "2025-03-03",
                "2027-01-01"
        );

        String json = objectMapper.writeValueAsString(command);

        postman.perform(post("/api/v1/positions/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.messages[0]").value("Illegal application state."));
    }
}