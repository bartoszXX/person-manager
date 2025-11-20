package pl.kurs.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import pl.kurs.Application;
import pl.kurs.model.dto.ImportStatusDto;
import pl.kurs.repository.ImportStatusRepository;
import pl.kurs.repository.PersonRepository;

import java.nio.charset.StandardCharsets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest(classes = Application.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ImportControllerTest {

    @Autowired
    private MockMvc postman;

    @Autowired
    private ImportStatusRepository importStatusRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PersonRepository personRepository;

    @BeforeEach
    void setUp() {
        importStatusRepository.deleteAll();
        personRepository.deleteAll();
    }

    @WithMockUser(username = "importer", roles = "IMPORTER")
    @Test
    void shouldImportFileAndReturnImportStatus() throws Exception {
        String content = "retiree,Name0,Surname0,52121684249,160.5,98.2,user0@example.com,4376.73,43";
        MockMultipartFile file = new MockMultipartFile("people", "test.csv", "text/csv", content.getBytes(StandardCharsets.UTF_8));

        postman.perform(multipart("/api/v1/import")
                        .file(file))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.submitDate").value(Matchers.notNullValue()))
                .andExpect(jsonPath("$.startDate").value(Matchers.nullValue()))
                .andExpect(jsonPath("$.finishDate").value(Matchers.nullValue()))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.processed").value(0))
                .andExpect(jsonPath("$.fileName").value("test.csv"))
                .andExpect(jsonPath("$.failedReason").doesNotExist())
                .andReturn()
                .getResponse()
                .getContentAsString();
    }

    @Test
    @WithMockUser(username = "importer", roles = "IMPORTER")
    void shouldSetImportStatusToFailedWhenImportFails() throws Exception {
        String content = "retiree,Name0,Surname0,07320535269,ERROR,98.6,user0@example.com,4223.53,28";
        MockMultipartFile file = new MockMultipartFile("people", "test.csv", "text/csv", content.getBytes(StandardCharsets.UTF_8));

        String responseJson = postman.perform(multipart("/api/v1/import")
                        .file(file))
                .andExpect(status().isAccepted())
                .andReturn()
                .getResponse()
                .getContentAsString();

        ImportStatusDto importStatusDto = objectMapper.readValue(responseJson, ImportStatusDto.class);

        postman.perform(MockMvcRequestBuilders.get("/api/v1/import/" + importStatusDto.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FAILED"))
                .andExpect(jsonPath("$.failedReason").value("For input string: \"ERROR\""));
    }

}
