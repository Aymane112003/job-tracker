package org.aymane.jobtracker.jobapplication;

import org.aymane.jobtracker.common.exception.GlobalExceptionHandler;
import org.aymane.jobtracker.common.exception.ResourceNotFoundException;
import org.aymane.jobtracker.jobapplication.dto.JobApplicationRequest;
import org.aymane.jobtracker.jobapplication.dto.JobApplicationResponse;
import org.aymane.jobtracker.jobapplication.dto.JobApplicationStatusUpdateRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(JobApplicationController.class)
@Import(GlobalExceptionHandler.class)
class JobApplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JobApplicationService jobApplicationService;

    @Test
    void getApplications_shouldReturnAllApplications() throws Exception {
        List<JobApplicationResponse> applications = List.of(
                createResponse(1L, ApplicationStatus.ENVOYEE),
                createResponse(2L, ApplicationStatus.ENTRETIEN_RH)
        );

        when(jobApplicationService.getApplications()).thenReturn(applications);

        mockMvc.perform(get("/applications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].status").value("ENVOYEE"))
                .andExpect(jsonPath("$[0].jobOfferId").value(1))
                .andExpect(jsonPath("$[0].jobOfferTitle").value("Java Backend Developer"))
                .andExpect(jsonPath("$[0].companyId").value(1))
                .andExpect(jsonPath("$[0].companyName").value("Capgemini"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].status").value("ENTRETIEN_RH"));

        verify(jobApplicationService).getApplications();
    }

    @Test
    void getApplication_whenApplicationExists_shouldReturnApplication() throws Exception {
        JobApplicationResponse response = createResponse(1L, ApplicationStatus.ENVOYEE);

        when(jobApplicationService.getApplication(1L)).thenReturn(response);

        mockMvc.perform(get("/applications/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.applicationDate").value("2026-06-01"))
                .andExpect(jsonPath("$.status").value("ENVOYEE"))
                .andExpect(jsonPath("$.notes").value("Applied on company website"))
                .andExpect(jsonPath("$.jobOfferId").value(1))
                .andExpect(jsonPath("$.jobOfferTitle").value("Java Backend Developer"))
                .andExpect(jsonPath("$.companyId").value(1))
                .andExpect(jsonPath("$.companyName").value("Capgemini"));

        verify(jobApplicationService).getApplication(1L);
    }

    @Test
    void getApplication_whenApplicationDoesNotExist_shouldReturn404() throws Exception {
        when(jobApplicationService.getApplication(99L))
                .thenThrow(new ResourceNotFoundException("Job application not found with id: 99"));

        mockMvc.perform(get("/applications/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Job application not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/applications/99"))
                .andExpect(jsonPath("$.errors", hasSize(0)));

        verify(jobApplicationService).getApplication(99L);
    }

    @Test
    void getApplicationsByStatus_shouldReturnApplications() throws Exception {
        List<JobApplicationResponse> applications = List.of(
                createResponse(1L, ApplicationStatus.ENTRETIEN_RH)
        );

        when(jobApplicationService.getApplicationsByStatus(ApplicationStatus.ENTRETIEN_RH))
                .thenReturn(applications);

        mockMvc.perform(get("/applications/status/ENTRETIEN_RH"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].status").value("ENTRETIEN_RH"));

        verify(jobApplicationService).getApplicationsByStatus(ApplicationStatus.ENTRETIEN_RH);
    }

    @Test
    void createApplication_whenRequestIsValid_shouldReturn201() throws Exception {
        JobApplicationResponse response = createResponse(1L, ApplicationStatus.ENVOYEE);

        when(jobApplicationService.createApplication(any(JobApplicationRequest.class))).thenReturn(response);

        String jsonRequest = """
                {
                  "applicationDate": "2026-06-01",
                  "status": "ENVOYEE",
                  "notes": "Applied on company website",
                  "jobOfferId": 1
                }
                """;

        mockMvc.perform(post("/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/applications/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("ENVOYEE"))
                .andExpect(jsonPath("$.jobOfferId").value(1))
                .andExpect(jsonPath("$.companyName").value("Capgemini"));

        verify(jobApplicationService).createApplication(any(JobApplicationRequest.class));
    }

    @Test
    void createApplication_whenStatusIsMissing_shouldReturn400() throws Exception {
        String jsonRequest = """
                {
                  "applicationDate": "2026-06-01",
                  "notes": "Applied on company website",
                  "jobOfferId": 1
                }
                """;

        mockMvc.perform(post("/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.path").value("/applications"))
                .andExpect(jsonPath("$.errors").isArray());

        verifyNoInteractions(jobApplicationService);
    }

    @Test
    void createApplication_whenJobOfferIdIsMissing_shouldReturn400() throws Exception {
        String jsonRequest = """
                {
                  "applicationDate": "2026-06-01",
                  "status": "ENVOYEE",
                  "notes": "Applied on company website"
                }
                """;

        mockMvc.perform(post("/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.path").value("/applications"));

        verifyNoInteractions(jobApplicationService);
    }

    @Test
    void createApplication_whenApplicationDateIsFuture_shouldReturn400() throws Exception {
        String jsonRequest = """
                {
                  "applicationDate": "2999-01-01",
                  "status": "ENVOYEE",
                  "notes": "Applied on company website",
                  "jobOfferId": 1
                }
                """;

        mockMvc.perform(post("/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.path").value("/applications"));

        verifyNoInteractions(jobApplicationService);
    }

    @Test
    void createApplication_whenJobOfferDoesNotExist_shouldReturn404() throws Exception {
        when(jobApplicationService.createApplication(any(JobApplicationRequest.class)))
                .thenThrow(new ResourceNotFoundException("Job offer not found with id: 99"));

        String jsonRequest = """
                {
                  "applicationDate": "2026-06-01",
                  "status": "ENVOYEE",
                  "notes": "Applied on company website",
                  "jobOfferId": 99
                }
                """;

        mockMvc.perform(post("/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Job offer not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/applications"));

        verify(jobApplicationService).createApplication(any(JobApplicationRequest.class));
    }

    @Test
    void updateApplication_whenRequestIsValid_shouldReturn200() throws Exception {
        JobApplicationResponse response = createResponse(1L, ApplicationStatus.ENTRETIEN_RH);

        when(jobApplicationService.updateApplication(eq(1L), any(JobApplicationRequest.class)))
                .thenReturn(response);

        String jsonRequest = """
                {
                  "applicationDate": "2026-06-01",
                  "status": "ENTRETIEN_RH",
                  "notes": "HR interview planned",
                  "jobOfferId": 1
                }
                """;

        mockMvc.perform(put("/applications/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("ENTRETIEN_RH"));

        verify(jobApplicationService).updateApplication(eq(1L), any(JobApplicationRequest.class));
    }

    @Test
    void updateApplicationStatus_whenRequestIsValid_shouldReturn200() throws Exception {
        JobApplicationResponse response = createResponse(1L, ApplicationStatus.ENTRETIEN_TECH);

        when(jobApplicationService.updateApplicationStatus(eq(1L), any(JobApplicationStatusUpdateRequest.class)))
                .thenReturn(response);

        String jsonRequest = """
                {
                  "status": "ENTRETIEN_TECH"
                }
                """;

        mockMvc.perform(patch("/applications/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("ENTRETIEN_TECH"));

        verify(jobApplicationService).updateApplicationStatus(eq(1L), any(JobApplicationStatusUpdateRequest.class));
    }

    @Test
    void updateApplicationStatus_whenStatusIsMissing_shouldReturn400() throws Exception {
        String jsonRequest = """
                {
                }
                """;

        mockMvc.perform(patch("/applications/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.path").value("/applications/1/status"));

        verifyNoInteractions(jobApplicationService);
    }

    @Test
    void updateApplication_whenApplicationDoesNotExist_shouldReturn404() throws Exception {
        when(jobApplicationService.updateApplication(eq(99L), any(JobApplicationRequest.class)))
                .thenThrow(new ResourceNotFoundException("Job application not found with id: 99"));

        String jsonRequest = """
                {
                  "applicationDate": "2026-06-01",
                  "status": "ENVOYEE",
                  "notes": "Applied on company website",
                  "jobOfferId": 1
                }
                """;

        mockMvc.perform(put("/applications/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Job application not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/applications/99"));

        verify(jobApplicationService).updateApplication(eq(99L), any(JobApplicationRequest.class));
    }

    @Test
    void deleteApplication_whenApplicationExists_shouldReturn204() throws Exception {
        doNothing().when(jobApplicationService).deleteApplication(1L);

        mockMvc.perform(delete("/applications/1"))
                .andExpect(status().isNoContent());

        verify(jobApplicationService).deleteApplication(1L);
    }

    @Test
    void deleteApplication_whenApplicationDoesNotExist_shouldReturn404() throws Exception {
        doThrow(new ResourceNotFoundException("Job application not found with id: 99"))
                .when(jobApplicationService)
                .deleteApplication(99L);

        mockMvc.perform(delete("/applications/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Job application not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/applications/99"))
                .andExpect(jsonPath("$.errors", hasSize(0)));

        verify(jobApplicationService).deleteApplication(99L);
    }

    private JobApplicationResponse createResponse(Long id, ApplicationStatus status) {
        return new JobApplicationResponse(
                id,
                LocalDate.of(2026, 6, 1),
                status,
                "Applied on company website",
                1L,
                "Java Backend Developer",
                1L,
                "Capgemini"
        );
    }
}