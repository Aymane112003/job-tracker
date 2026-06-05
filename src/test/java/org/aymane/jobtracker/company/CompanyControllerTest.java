package org.aymane.jobtracker.company;

import org.aymane.jobtracker.common.exception.GlobalExceptionHandler;
import org.aymane.jobtracker.common.exception.ResourceNotFoundException;
import org.aymane.jobtracker.company.dto.CompanyRequest;
import org.aymane.jobtracker.company.dto.CompanyResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CompanyController.class)
@Import(GlobalExceptionHandler.class)
class CompanyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CompanyService companyService;

    @Test
    void getCompanies_shouldReturnAllCompanies() throws Exception {
        List<CompanyResponse> companies = List.of(
                new CompanyResponse(1L, "Capgemini", "Casablanca", "https://www.capgemini.com"),
                new CompanyResponse(2L, "Sopra Steria", "Rabat", "https://www.soprasteria.com")
        );

        when(companyService.getCompanies()).thenReturn(companies);

        mockMvc.perform(get("/companies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))

                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Capgemini"))
                .andExpect(jsonPath("$[0].city").value("Casablanca"))
                .andExpect(jsonPath("$[0].website").value("https://www.capgemini.com"))

                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].name").value("Sopra Steria"))
                .andExpect(jsonPath("$[1].city").value("Rabat"))
                .andExpect(jsonPath("$[1].website").value("https://www.soprasteria.com"));

        verify(companyService).getCompanies();
    }

    @Test
    void getCompany_whenCompanyExists_shouldReturnCompany() throws Exception {
        CompanyResponse response = new CompanyResponse(
                1L,
                "Capgemini",
                "Casablanca",
                "https://www.capgemini.com"
        );

        when(companyService.getCompany(1L)).thenReturn(response);

        mockMvc.perform(get("/companies/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Capgemini"))
                .andExpect(jsonPath("$.city").value("Casablanca"))
                .andExpect(jsonPath("$.website").value("https://www.capgemini.com"));

        verify(companyService).getCompany(1L);
    }

    @Test
    void getCompany_whenCompanyDoesNotExist_shouldReturn404() throws Exception {
        when(companyService.getCompany(99L))
                .thenThrow(new ResourceNotFoundException("Company not found with id: 99"));

        mockMvc.perform(get("/companies/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Company not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/companies/99"))
                .andExpect(jsonPath("$.errors", hasSize(0)));

        verify(companyService).getCompany(99L);
    }

    @Test
    void createCompany_whenRequestIsValid_shouldReturn201() throws Exception {
        CompanyResponse response = new CompanyResponse(
                1L,
                "Capgemini",
                "Casablanca",
                "https://www.capgemini.com"
        );

        when(companyService.createCompany(any(CompanyRequest.class))).thenReturn(response);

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
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/companies/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Capgemini"))
                .andExpect(jsonPath("$.city").value("Casablanca"))
                .andExpect(jsonPath("$.website").value("https://www.capgemini.com"));

        verify(companyService).createCompany(any(CompanyRequest.class));
    }

    @Test
    void createCompany_whenNameIsBlank_shouldReturn400() throws Exception {
        String jsonRequest = """
                {
                  "name": "",
                  "city": "Casablanca",
                  "website": "https://www.capgemini.com"
                }
                """;

        mockMvc.perform(post("/companies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.path").value("/companies"))
                .andExpect(jsonPath("$.errors").isArray());

        verifyNoInteractions(companyService);
    }

    @Test
    void createCompany_whenWebsiteIsInvalid_shouldReturn400() throws Exception {
        String jsonRequest = """
                {
                  "name": "Capgemini",
                  "city": "Casablanca",
                  "website": "invalid-website"
                }
                """;

        mockMvc.perform(post("/companies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.path").value("/companies"))
                .andExpect(jsonPath("$.errors").isArray());

        verifyNoInteractions(companyService);
    }

    @Test
    void updateCompany_whenRequestIsValid_shouldReturn200() throws Exception {
        CompanyResponse response = new CompanyResponse(
                1L,
                "Capgemini Maroc",
                "Casablanca",
                "https://www.capgemini.com"
        );

        when(companyService.updateCompany(eq(1L), any(CompanyRequest.class))).thenReturn(response);

        String jsonRequest = """
                {
                  "name": "Capgemini Maroc",
                  "city": "Casablanca",
                  "website": "https://www.capgemini.com"
                }
                """;

        mockMvc.perform(put("/companies/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Capgemini Maroc"))
                .andExpect(jsonPath("$.city").value("Casablanca"))
                .andExpect(jsonPath("$.website").value("https://www.capgemini.com"));

        verify(companyService).updateCompany(eq(1L), any(CompanyRequest.class));
    }

    @Test
    void updateCompany_whenCompanyDoesNotExist_shouldReturn404() throws Exception {
        when(companyService.updateCompany(eq(99L), any(CompanyRequest.class)))
                .thenThrow(new ResourceNotFoundException("Company not found with id: 99"));

        String jsonRequest = """
                {
                  "name": "Capgemini Maroc",
                  "city": "Casablanca",
                  "website": "https://www.capgemini.com"
                }
                """;

        mockMvc.perform(put("/companies/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Company not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/companies/99"))
                .andExpect(jsonPath("$.errors", hasSize(0)));

        verify(companyService).updateCompany(eq(99L), any(CompanyRequest.class));
    }

    @Test
    void deleteCompany_whenCompanyExists_shouldReturn204() throws Exception {
        doNothing().when(companyService).deleteCompany(1L);

        mockMvc.perform(delete("/companies/1"))
                .andExpect(status().isNoContent());

        verify(companyService).deleteCompany(1L);
    }

    @Test
    void deleteCompany_whenCompanyDoesNotExist_shouldReturn404() throws Exception {
        doThrow(new ResourceNotFoundException("Company not found with id: 99"))
                .when(companyService)
                .deleteCompany(99L);

        mockMvc.perform(delete("/companies/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Company not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/companies/99"))
                .andExpect(jsonPath("$.errors", hasSize(0)));

        verify(companyService).deleteCompany(99L);
    }
}