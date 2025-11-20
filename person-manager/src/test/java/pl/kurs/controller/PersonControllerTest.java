package pl.kurs.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import org.hamcrest.Matchers;
import org.hibernate.Session;
import org.hibernate.stat.Statistics;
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
import pl.kurs.model.Retiree;
import pl.kurs.model.command.CreateEmployeePositionCommand;
import pl.kurs.model.command.CreatePersonCommand;
import pl.kurs.model.command.EditPersonCommand;
import pl.kurs.repository.PersonRepository;
import pl.kurs.service.PersonService;
import pl.kurs.service.PositionService;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest(classes = Application.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PersonControllerTest {
    @Autowired
    private MockMvc postman;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private PositionService positionService;

    @Autowired
    private PersonService personService;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("DELETE FROM position");
        jdbcTemplate.execute("DELETE FROM person");
    }

    @WithMockUser(username = "admin", roles = "ADMIN")
    @Test
    void shouldReturnAllPeople() throws Exception {
        long id1 = personService.create(new CreatePersonCommand(
                "retiree",
                List.of(
                        new PersonParameter("firstName", "Maciek312"),
                        new PersonParameter("lastName", "Kowalski"),
                        new PersonParameter("pesel", "02510112367"),
                        new PersonParameter("height", "180"),
                        new PersonParameter("weight", "75"),
                        new PersonParameter("email", "jan.kowalski@student.pl"),
                        new PersonParameter("pension", "1210.00"),
                        new PersonParameter("yearsWorked", "47")
                )
        )).getId();

        long id2 = personService.create(new CreatePersonCommand(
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

        System.out.println("id2 ma wartoc: "+id2);


        String searchBody = """
                {
                  "criteria": []
                }
                """;

        postman.perform(post("/api/v1/people/_search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(searchBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numberOfElements").value(2))

                .andExpect(jsonPath("$.content[*].id").value(Matchers.containsInAnyOrder((int) id1, (int) id2)))
                .andExpect(jsonPath("$.content[*].firstName").value(Matchers.containsInAnyOrder("Maciek312", "Anna")))
                .andExpect(jsonPath("$.content[*].lastName").value(Matchers.containsInAnyOrder("Kowalski", "Nowak")))
                .andExpect(jsonPath("$.content[*].birthdate").value(Matchers.containsInAnyOrder("2102-11-01", "1990-01-01")))
                .andExpect(jsonPath("$.content[*].gender").value(Matchers.containsInAnyOrder("FEMALE", "FEMALE")))
                .andExpect(jsonPath("$.content[*].height").value(Matchers.containsInAnyOrder(180.0, 165.0)))
                .andExpect(jsonPath("$.content[*].weight").value(Matchers.containsInAnyOrder(75.0, 60.0)))
                .andExpect(jsonPath("$.content[*].email").value(Matchers.containsInAnyOrder("jan.kowalski@student.pl", "anna.nowak@company.pl")))
                .andExpect(jsonPath("$.content[*].version").value(Matchers.containsInAnyOrder(0, 0)))
                .andExpect(jsonPath("$.content[*].pension").value(Matchers.containsInAnyOrder(1210.00)))
                .andExpect(jsonPath("$.content[*].yearsWorked").value(Matchers.containsInAnyOrder(47)))
                .andExpect(jsonPath("$.content[*].employmentStartDate").value(Matchers.containsInAnyOrder("2021-04-01")))
                .andExpect(jsonPath("$.content[*].currentPosition").value(Matchers.containsInAnyOrder(Matchers.nullValue())))
                .andExpect(jsonPath("$.content[*].salary").value(Matchers.containsInAnyOrder(Matchers.nullValue())))
                .andExpect(jsonPath("$.content[*].positions").value(Matchers.containsInAnyOrder(0)));

    }

    @WithMockUser(username = "admin", roles = "ADMIN")
    @Test
    void shouldAddPerson() throws Exception {
        CreatePersonCommand command = new CreatePersonCommand(
                "retiree",
                List.of(
                        new PersonParameter("firstName", "Maciek312"),
                        new PersonParameter("lastName", "Kowalski"),
                        new PersonParameter("pesel", "02510112367"),
                        new PersonParameter("height", "180"),
                        new PersonParameter("weight", "75"),
                        new PersonParameter("email", "jan.kowalski@student.pl"),
                        new PersonParameter("pension", "1210.00"),
                        new PersonParameter("yearsWorked", "47")
                )
        );

        String json = objectMapper.writeValueAsString(command);

        String responseJson = postman.perform(post("/api/v1/people")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.firstName").value("Maciek312"))
                .andExpect(jsonPath("$.lastName").value("Kowalski"))
                .andExpect(jsonPath("$.birthdate").value("2102-11-01"))
                .andExpect(jsonPath("$.gender").value("FEMALE"))
                .andExpect(jsonPath("$.height").value(180.0))
                .andExpect(jsonPath("$.weight").value(75.0))
                .andExpect(jsonPath("$.email").value("jan.kowalski@student.pl"))
                .andExpect(jsonPath("$.version").value(0))
                .andExpect(jsonPath("$.pension").value(1210.00))
                .andExpect(jsonPath("$.yearsWorked").value(47))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Retiree saved = objectMapper.readValue(responseJson, Retiree.class);

        Retiree recentlyAdded = (Retiree) personRepository.findById(saved.getId()).get();

        assertEquals("Maciek312", recentlyAdded.getFirstName());
        assertEquals("Kowalski", recentlyAdded.getLastName());
        assertEquals("02510112367", recentlyAdded.getPesel());
        assertEquals("FEMALE", recentlyAdded.getGender().toString());
        assertEquals(LocalDate.parse("2102-11-01"), recentlyAdded.getBirthdate());
        assertEquals(180.0, recentlyAdded.getHeight());
        assertEquals(75.0, recentlyAdded.getWeight());
        assertEquals("jan.kowalski@student.pl", recentlyAdded.getEmail());
        assertEquals(1210.0, recentlyAdded.getPension());
        assertEquals(47, recentlyAdded.getYearsWorked());
        assertEquals(0, recentlyAdded.getVersion());
    }

    @WithMockUser(username = "admin", roles = "ADMIN")
    @Test
    void shouldEditPerson() throws Exception {
        Session session = entityManager.unwrap(Session.class);
        Statistics statistics = session.getSessionFactory().getStatistics();
        statistics.setStatisticsEnabled(true);

        long id = personService.create(new CreatePersonCommand(
                "retiree",
                List.of(
                        new PersonParameter("firstName", "Maciek312"),
                        new PersonParameter("lastName", "Kowalski"),
                        new PersonParameter("pesel", "02510112367"),
                        new PersonParameter("height", "180"),
                        new PersonParameter("weight", "75"),
                        new PersonParameter("email", "jan.kowalski@student.pl"),
                        new PersonParameter("pension", "1210.00"),
                        new PersonParameter("yearsWorked", "47")
                )
        )).getId();

        EditPersonCommand command = new EditPersonCommand(
                "retiree",
                List.of(
                        new PersonParameter("firstName", "Anna"),
                        new PersonParameter("lastName", "Nowak"),
                        new PersonParameter("pesel", "90010112345"),
                        new PersonParameter("height", "165"),
                        new PersonParameter("weight", "60"),
                        new PersonParameter("email", "anna.nowak@company.pl"),
                        new PersonParameter("pension", "2210.00"),
                        new PersonParameter("yearsWorked", "37")
                ),
                0L
        );

        statistics.clear();

        String json = objectMapper.writeValueAsString(command);

        postman.perform(put("/api/v1/people/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.firstName").value("Anna"))
                .andExpect(jsonPath("$.lastName").value("Nowak"))
                .andExpect(jsonPath("$.birthdate").value("1990-01-01"))
                .andExpect(jsonPath("$.gender").value("FEMALE"))
                .andExpect(jsonPath("$.height").value(165.0))
                .andExpect(jsonPath("$.weight").value(60.0))
                .andExpect(jsonPath("$.email").value("anna.nowak@company.pl"))
                .andExpect(jsonPath("$.version").value(1))
                .andExpect(jsonPath("$.pension").value(2210.00))
                .andExpect(jsonPath("$.yearsWorked").value(37));

        Retiree edited = (Retiree) personRepository.findById(id).get();

        assertEquals("Anna", edited.getFirstName());
        assertEquals("Nowak", edited.getLastName());
        assertEquals("90010112345", edited.getPesel());
        assertEquals("FEMALE", edited.getGender().toString());
        assertEquals(LocalDate.parse("1990-01-01"), edited.getBirthdate());
        assertEquals(165.0, edited.getHeight());
        assertEquals(60.0, edited.getWeight());
        assertEquals("anna.nowak@company.pl", edited.getEmail());
        assertEquals(2210.0, edited.getPension());
        assertEquals(37, edited.getYearsWorked());
        assertEquals(1, edited.getVersion());
        assertEquals(3, statistics.getPrepareStatementCount(), "Exactly 2 SQL statements should be executed during the edit operation + 1 findById");
    }

    @WithMockUser(username = "admin", roles = "ADMIN")
    @Test
    void shouldNotCreatePerson_UnknownType() throws Exception {
        CreatePersonCommand command = new CreatePersonCommand(
                "nothing",
                List.of(
                        new PersonParameter("firstName", "Maciek312"),
                        new PersonParameter("lastName", "Kowalski"),
                        new PersonParameter("pesel", "02510112367"),
                        new PersonParameter("height", "180"),
                        new PersonParameter("weight", "75"),
                        new PersonParameter("email", "jan.kowalski@student.pl"),
                        new PersonParameter("pension", "1210.00"),
                        new PersonParameter("yearsWorked", "47")
                )
        );

        String json = objectMapper.writeValueAsString(command);

        postman.perform(post("/api/v1/people")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.messages[0]").value("UNKNOWN_PERSON_TYPE"));
    }

    @WithMockUser(username = "admin", roles = "ADMIN")
    @Test
    void shouldExecuteOnlyOneSelectWhenSearchingForEmployeeType() throws Exception {
        Session session = entityManager.unwrap(Session.class);
        Statistics statistics = session.getSessionFactory().getStatistics();
        statistics.setStatisticsEnabled(true);

        personService.create(new CreatePersonCommand(
                "retiree",
                List.of(
                        new PersonParameter("firstName", "Maciek312"),
                        new PersonParameter("lastName", "Kowalski"),
                        new PersonParameter("pesel", "02510112367"),
                        new PersonParameter("height", "180"),
                        new PersonParameter("weight", "75"),
                        new PersonParameter("email", "jan.kowalski@student.pl"),
                        new PersonParameter("pension", "1210.00"),
                        new PersonParameter("yearsWorked", "47")
                )));

        long id1 = personService.create(new CreatePersonCommand(
                "employee",
                List.of(
                        new PersonParameter("firstName", "Anna"),
                        new PersonParameter("lastName", "Nowak"),
                        new PersonParameter("pesel", "90010112345"),
                        new PersonParameter("height", "165"),
                        new PersonParameter("weight", "60"),
                        new PersonParameter("email", "anna.nowak@company.pl"),
                        new PersonParameter("employmentStartDate", "2021-04-01")
                ))).getId();
        
        positionService.createPosition(id1, new CreateEmployeePositionCommand(
                "Software Engineer",
                8500.00,
                id1,
                "2025-01-01",
                "2026-01-01"
        ));

        long id2 = personService.create(new CreatePersonCommand(
                "employee",
                List.of(
                        new PersonParameter("firstName", "Pawel"),
                        new PersonParameter("lastName", "Kowal"),
                        new PersonParameter("pesel", "50080511736"),
                        new PersonParameter("height", "168"),
                        new PersonParameter("weight", "79"),
                        new PersonParameter("email", "pawel.kowal@company.pl"),
                        new PersonParameter("employmentStartDate", "2022-04-01")
                ))).getId();

        String searchBody = """
                {
                  "criteria": [
                    { "key": "type", "value": "employee" }
                  ]
                }
                """;

        statistics.clear();

        postman.perform(post("/api/v1/people/_search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(searchBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numberOfElements").value(2))

                .andExpect(jsonPath("$.content[*].id").value(Matchers.containsInAnyOrder((int) id1, (int) id2)))
                .andExpect(jsonPath("$.content[*].firstName").value(Matchers.containsInAnyOrder("Pawel", "Anna")))
                .andExpect(jsonPath("$.content[*].lastName").value(Matchers.containsInAnyOrder("Kowal", "Nowak")))
                .andExpect(jsonPath("$.content[*].birthdate").value(Matchers.containsInAnyOrder("1950-08-05", "1990-01-01")))
                .andExpect(jsonPath("$.content[*].gender").value(Matchers.containsInAnyOrder("MALE", "FEMALE")))
                .andExpect(jsonPath("$.content[*].height").value(Matchers.containsInAnyOrder(168.0, 165.0)))
                .andExpect(jsonPath("$.content[*].weight").value(Matchers.containsInAnyOrder(79.0, 60.0)))
                .andExpect(jsonPath("$.content[*].email").value(Matchers.containsInAnyOrder("pawel.kowal@company.pl", "anna.nowak@company.pl")))
                .andExpect(jsonPath("$.content[*].version").value(Matchers.containsInAnyOrder(0, 0)))
                .andExpect(jsonPath("$.content[*].employmentStartDate").value(Matchers.containsInAnyOrder("2021-04-01", "2022-04-01")))
                .andExpect(jsonPath("$.content[?(@.id == " + id1 + ")].currentPosition").value("Software Engineer"))
                .andExpect(jsonPath("$.content[?(@.id == " + id2 + ")].currentPosition").value(Matchers.contains(Matchers.nullValue())))
                .andExpect(jsonPath("$.content[?(@.id == " + id1 + ")].salary").value(Matchers.contains(8500.0)))
                .andExpect(jsonPath("$.content[?(@.id == " + id2 + ")].salary").value(Matchers.contains(Matchers.nullValue())))
                .andExpect(jsonPath("$.content[*].positions").value(Matchers.containsInAnyOrder(0, 1)));

        assertEquals(1, statistics.getPrepareStatementCount(), "Exactly 1 SQL statement should be executed during the search");
    }
}