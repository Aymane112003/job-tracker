package org.aymane.jobtracker.joboffer;

import org.aymane.jobtracker.common.exception.GlobalExceptionHandler;
import org.aymane.jobtracker.common.exception.ResourceNotFoundException;
import org.aymane.jobtracker.joboffer.dto.JobOfferRequest;
import org.aymane.jobtracker.joboffer.dto.JobOfferResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(JobOfferController.class)
@Import(GlobalExceptionHandler.class)
class JobOfferControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JobOfferService jobOfferService;

    @Test
    void getJobOffers_shouldReturnAllJobOffers() throws Exception {
        List<JobOfferResponse> offers = List.of(
                new JobOfferResponse(
                        1L,
                        "Java Backend Developer",
                        "Build REST APIs",
                        "Java, Spring Boot",
                        BigDecimal.valueOf(45000),
                        1L,
                        "Capgemini"
                ),
                new JobOfferResponse(
                        2L,
                        "Full Stack Developer",
                        "Build web apps",
                        "Java, Angular",
                        BigDecimal.valueOf(50000),
                        1L,
                        "Capgemini"
                )
        );

        when(jobOfferService.getJobOffers()).thenReturn(offers);

        mockMvc.perform(get("/job-offers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))

                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Java Backend Developer"))
                .andExpect(jsonPath("$[0].description").value("Build REST APIs"))
                .andExpect(jsonPath("$[0].technologies").value("Java, Spring Boot"))
                .andExpect(jsonPath("$[0].salary").value(45000))
                .andExpect(jsonPath("$[0].companyId").value(1))
                .andExpect(jsonPath("$[0].companyName").value("Capgemini"))

                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].title").value("Full Stack Developer"))
                .andExpect(jsonPath("$[1].companyId").value(1))
                .andExpect(jsonPath("$[1].companyName").value("Capgemini"));

        verify(jobOfferService).getJobOffers();
    }

    @Test
    void getJobOffer_whenJobOfferExists_shouldReturnJobOffer() throws Exception {
        JobOfferResponse response = new JobOfferResponse(
                1L,
                "Java Backend Developer",
                "Build REST APIs",
                "Java, Spring Boot",
                BigDecimal.valueOf(45000),
                1L,
                "Capgemini"
        );

        when(jobOfferService.getJobOffer(1L)).thenReturn(response);

        mockMvc.perform(get("/job-offers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Java Backend Developer"))
                .andExpect(jsonPath("$.description").value("Build REST APIs"))
                .andExpect(jsonPath("$.technologies").value("Java, Spring Boot"))
                .andExpect(jsonPath("$.salary").value(45000))
                .andExpect(jsonPath("$.companyId").value(1))
                .andExpect(jsonPath("$.companyName").value("Capgemini"));

        verify(jobOfferService).getJobOffer(1L);
    }

    @Test
    void getJobOffer_whenJobOfferDoesNotExist_shouldReturn404() throws Exception {
        when(jobOfferService.getJobOffer(99L))
                .thenThrow(new ResourceNotFoundException("Job offer not found with id: 99"));

        mockMvc.perform(get("/job-offers/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Job offer not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/job-offers/99"))
                .andExpect(jsonPath("$.errors", hasSize(0)));

        verify(jobOfferService).getJobOffer(99L);
    }

    @Test
    void getJobOffersByCompany_whenCompanyExists_shouldReturnJobOffers() throws Exception {
        List<JobOfferResponse> offers = List.of(
                new JobOfferResponse(
                        1L,
                        "Java Backend Developer",
                        "Build REST APIs",
                        "Java, Spring Boot",
                        BigDecimal.valueOf(45000),
                        1L,
                        "Capgemini"
                )
        );

        when(jobOfferService.getJobOffersByCompany(1L)).thenReturn(offers);

        mockMvc.perform(get("/job-offers/company/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].companyId").value(1))
                .andExpect(jsonPath("$[0].companyName").value("Capgemini"));

        verify(jobOfferService).getJobOffersByCompany(1L);
    }

    @Test
    void getJobOffersByCompany_whenCompanyDoesNotExist_shouldReturn404() throws Exception {
        when(jobOfferService.getJobOffersByCompany(99L))
                .thenThrow(new ResourceNotFoundException("Company not found with id: 99"));

        mockMvc.perform(get("/job-offers/company/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Company not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/job-offers/company/99"));

        verify(jobOfferService).getJobOffersByCompany(99L);
    }

    @Test
    void createJobOffer_whenRequestIsValid_shouldReturn201() throws Exception {
        JobOfferResponse response = new JobOfferResponse(
                1L,
                "Java Backend Developer",
                "Build REST APIs",
                "Java, Spring Boot",
                BigDecimal.valueOf(45000),
                1L,
                "Capgemini"
        );

        when(jobOfferService.createJobOffer(any(JobOfferRequest.class))).thenReturn(response);

        String jsonRequest = """
                {
                  "title": "Java Backend Developer",
                  "description": "Build REST APIs",
                  "technologies": "Java, Spring Boot",
                  "salary": 45000,
                  "companyId": 1
                }
                """;

        mockMvc.perform(post("/job-offers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/job-offers/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Java Backend Developer"))
                .andExpect(jsonPath("$.description").value("Build REST APIs"))
                .andExpect(jsonPath("$.technologies").value("Java, Spring Boot"))
                .andExpect(jsonPath("$.salary").value(45000))
                .andExpect(jsonPath("$.companyId").value(1))
                .andExpect(jsonPath("$.companyName").value("Capgemini"));

        verify(jobOfferService).createJobOffer(any(JobOfferRequest.class));
    }

    @Test
    void createJobOffer_whenTitleIsBlank_shouldReturn400() throws Exception {
        String jsonRequest = """
                {
                  "title": "",
                  "description": "Build REST APIs",
                  "technologies": "Java, Spring Boot",
                  "salary": 45000,
                  "companyId": 1
                }
                """;

        mockMvc.perform(post("/job-offers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.path").value("/job-offers"))
                .andExpect(jsonPath("$.errors").isArray());

        verifyNoInteractions(jobOfferService);
    }

    @Test
    void createJobOffer_whenCompanyIdIsMissing_shouldReturn400() throws Exception {
        String jsonRequest = """
                {
                  "title": "Java Backend Developer",
                  "description": "Build REST APIs",
                  "technologies": "Java, Spring Boot",
                  "salary": 45000
                }
                """;

        mockMvc.perform(post("/job-offers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.path").value("/job-offers"))
                .andExpect(jsonPath("$.errors").isArray());

        verifyNoInteractions(jobOfferService);
    }

    @Test
    void createJobOffer_whenSalaryIsNegative_shouldReturn400() throws Exception {
        String jsonRequest = """
                {
                  "title": "Java Backend Developer",
                  "description": "Build REST APIs",
                  "technologies": "Java, Spring Boot",
                  "salary": -1000,
                  "companyId": 1
                }
                """;

        mockMvc.perform(post("/job-offers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.path").value("/job-offers"))
                .andExpect(jsonPath("$.errors").isArray());

        verifyNoInteractions(jobOfferService);
    }

    @Test
    void createJobOffer_whenCompanyDoesNotExist_shouldReturn404() throws Exception {
        when(jobOfferService.createJobOffer(any(JobOfferRequest.class)))
                .thenThrow(new ResourceNotFoundException("Company not found with id: 99"));

        String jsonRequest = """
                {
                  "title": "Java Backend Developer",
                  "description": "Build REST APIs",
                  "technologies": "Java, Spring Boot",
                  "salary": 45000,
                  "companyId": 99
                }
                """;

        mockMvc.perform(post("/job-offers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Company not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/job-offers"));

        verify(jobOfferService).createJobOffer(any(JobOfferRequest.class));
    }

    @Test
    void updateJobOffer_whenRequestIsValid_shouldReturn200() throws Exception {
        JobOfferResponse response = new JobOfferResponse(
                1L,
                "Java Backend Developer Updated",
                "Build REST APIs and microservices",
                "Java, Spring Boot, Docker",
                BigDecimal.valueOf(55000),
                1L,
                "Capgemini"
        );

        when(jobOfferService.updateJobOffer(eq(1L), any(JobOfferRequest.class))).thenReturn(response);

        String jsonRequest = """
                {
                  "title": "Java Backend Developer Updated",
                  "description": "Build REST APIs and microservices",
                  "technologies": "Java, Spring Boot, Docker",
                  "salary": 55000,
                  "companyId": 1
                }
                """;

        mockMvc.perform(put("/job-offers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Java Backend Developer Updated"))
                .andExpect(jsonPath("$.description").value("Build REST APIs and microservices"))
                .andExpect(jsonPath("$.technologies").value("Java, Spring Boot, Docker"))
                .andExpect(jsonPath("$.salary").value(55000))
                .andExpect(jsonPath("$.companyId").value(1))
                .andExpect(jsonPath("$.companyName").value("Capgemini"));

        verify(jobOfferService).updateJobOffer(eq(1L), any(JobOfferRequest.class));
    }

    @Test
    void updateJobOffer_whenJobOfferDoesNotExist_shouldReturn404() throws Exception {
        when(jobOfferService.updateJobOffer(eq(99L), any(JobOfferRequest.class)))
                .thenThrow(new ResourceNotFoundException("Job offer not found with id: 99"));

        String jsonRequest = """
                {
                  "title": "Java Backend Developer",
                  "description": "Build REST APIs",
                  "technologies": "Java, Spring Boot",
                  "salary": 45000,
                  "companyId": 1
                }
                """;

        mockMvc.perform(put("/job-offers/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Job offer not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/job-offers/99"));

        verify(jobOfferService).updateJobOffer(eq(99L), any(JobOfferRequest.class));
    }

    @Test
    void deleteJobOffer_whenJobOfferExists_shouldReturn204() throws Exception {
        doNothing().when(jobOfferService).deleteJobOffer(1L);

        mockMvc.perform(delete("/job-offers/1"))
                .andExpect(status().isNoContent());

        verify(jobOfferService).deleteJobOffer(1L);
    }

    @Test
    void deleteJobOffer_whenJobOfferDoesNotExist_shouldReturn404() throws Exception {
        doThrow(new ResourceNotFoundException("Job offer not found with id: 99"))
                .when(jobOfferService)
                .deleteJobOffer(99L);

        mockMvc.perform(delete("/job-offers/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Job offer not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/job-offers/99"))
                .andExpect(jsonPath("$.errors", hasSize(0)));

        verify(jobOfferService).deleteJobOffer(99L);
    }
}