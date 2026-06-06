package org.aymane.jobtracker.exception;

import org.aymane.jobtracker.common.exception.GlobalExceptionHandler;
import org.aymane.jobtracker.company.CompanyController;
import org.aymane.jobtracker.company.CompanyService;
import org.aymane.jobtracker.company.dto.CompanyRequest;
import org.aymane.jobtracker.jobapplication.JobApplicationController;
import org.aymane.jobtracker.jobapplication.JobApplicationService;
import org.aymane.jobtracker.jobapplication.dto.JobApplicationRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({
        CompanyController.class,
        JobApplicationController.class
})
@Import(GlobalExceptionHandler.class)
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CompanyService companyService;

    @MockitoBean
    private JobApplicationService jobApplicationService;

    @Test
    void whenPathVariableTypeIsInvalid_shouldReturn400() throws Exception {
        mockMvc.perform(get("/companies/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Invalid value for parameter 'id'"))
                .andExpect(jsonPath("$.path").value("/companies/abc"))
                .andExpect(jsonPath("$.errors").isArray());

        verifyNoInteractions(companyService);
    }

    @Test
    void whenJsonBodyIsMalformed_shouldReturn400() throws Exception {
        String invalidJson = """
                {
                  "name": "Capgemini",
                  "city": "Casablanca",
                  "website": "https://www.capgemini.com"
                """;

        mockMvc.perform(post("/companies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Invalid request body. Please check JSON format, enum values, and date format."))
                .andExpect(jsonPath("$.path").value("/companies"))
                .andExpect(jsonPath("$.errors").isArray());

        verifyNoInteractions(companyService);
    }

    @Test
    void whenEnumValueIsInvalid_shouldReturn400() throws Exception {
        String invalidEnumJson = """
                {
                  "applicationDate": "2026-06-01",
                  "status": "ENVOYE",
                  "notes": "Invalid enum value",
                  "jobOfferId": 1
                }
                """;

        mockMvc.perform(post("/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidEnumJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Invalid request body. Please check JSON format, enum values, and date format."))
                .andExpect(jsonPath("$.path").value("/applications"))
                .andExpect(jsonPath("$.errors").isArray());

        verifyNoInteractions(jobApplicationService);
    }

    @Test
    void whenDateFormatIsInvalid_shouldReturn400() throws Exception {
        String invalidDateJson = """
                {
                  "applicationDate": "06/01/2026",
                  "status": "ENVOYEE",
                  "notes": "Invalid date format",
                  "jobOfferId": 1
                }
                """;

        mockMvc.perform(post("/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidDateJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Invalid request body. Please check JSON format, enum values, and date format."))
                .andExpect(jsonPath("$.path").value("/applications"))
                .andExpect(jsonPath("$.errors").isArray());

        verifyNoInteractions(jobApplicationService);
    }

    @Test
    void whenUnexpectedErrorOccurs_shouldReturn500() throws Exception {
        when(companyService.createCompany(any(CompanyRequest.class)))
                .thenThrow(new RuntimeException("Database unavailable"));

        String jsonRequest = """
                {
                  "name": "Capgemini",
                  "city": "Casablanca",
                  "website": "https://www.capgemini.com"
                }
                """;

        mockMvc.perform(post("/companies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.error").value("Internal Server Error"))
                .andExpect(jsonPath("$.message").value("An unexpected error occurred"))
                .andExpect(jsonPath("$.path").value("/companies"))
                .andExpect(jsonPath("$.errors").isArray());
    }
}